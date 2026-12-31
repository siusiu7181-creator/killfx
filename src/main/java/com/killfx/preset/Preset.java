package com.killfx.preset;


import com.killfx.effect.EffectConfig;
import com.killfx.trigger.TriggerConfig;
import java.util.ArrayList;
import java.util.List;

public class Preset {
    public String name = "New Preset";
    public TriggerConfig trigger = new TriggerConfig();
    public List<EffectConfig> effects = new ArrayList<EffectConfig>();
}

