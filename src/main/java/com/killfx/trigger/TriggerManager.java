package com.killfx.trigger;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;

import com.killfx.trigger.EntityFilter;
import com.killfx.trigger.KillSource;
import com.killfx.trigger.TriggerConfig;

public final class TriggerManager {
    public boolean shouldTrigger(TriggerConfig cfg, LivingEntity victim, boolean isLocalPlayer, boolean localKill, boolean damagedByLocal, boolean victimIsPlayer) {
        return this.entityMatches(cfg, victim, victimIsPlayer) && this.killMatches(cfg.killSource, isLocalPlayer, localKill, damagedByLocal, victimIsPlayer);
    }

    private boolean entityMatches(TriggerConfig cfg, LivingEntity v, boolean isPlayer) {
        if (v == null) {
            return switch (cfg.entityFilter) {
                case EntityFilter.ANY, EntityFilter.BLACKLIST -> true;
                case EntityFilter.PLAYERS -> isPlayer;
                default -> false;
            };
        }
        String id = EntityType.getKey((EntityType)v.getType()).toString();
        return switch (cfg.entityFilter) {
            default -> throw new MatchException(null, null);
            case EntityFilter.ANY -> true;
            case EntityFilter.PLAYERS -> isPlayer;
            case EntityFilter.HOSTILE -> v instanceof Enemy;
            case EntityFilter.PASSIVE -> {
                if (v instanceof Animal && !(v instanceof Enemy)) {
                    yield true;
                }
                yield false;
            }
            case EntityFilter.TAMED -> {
                TamableAnimal t;
                if (v instanceof TamableAnimal && (t = (TamableAnimal)v).isTame()) {
                    yield true;
                }
                yield false;
            }
            case EntityFilter.WHITELIST -> cfg.whitelist.contains(id);
            case EntityFilter.BLACKLIST -> !cfg.blacklist.contains(id);
        };
    }

    private boolean killMatches(KillSource src, boolean isLocalPlayer, boolean localKill, boolean damagedByLocal, boolean victimIsPlayer) {
        return switch (src) {
            default -> throw new MatchException(null, null);
            case KillSource.ANY_DEATH, KillSource.ALL_VISIBLE -> true;
            case KillSource.LOCAL_PLAYER_KILL -> {
                if (localKill && !isLocalPlayer) {
                    yield true;
                }
                yield false;
            }
            case KillSource.DAMAGED_BY_LOCAL -> {
                if (damagedByLocal && !isLocalPlayer) {
                    yield true;
                }
                yield false;
            }
            case KillSource.OTHER_PLAYER_DEATH -> victimIsPlayer && !isLocalPlayer;
        };
    }
}

