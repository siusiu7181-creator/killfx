package com.killfx.trigger;


import com.killfx.trigger.EntityFilter;
import com.killfx.trigger.KillSource;
import java.util.ArrayList;
import java.util.List;

public class TriggerConfig {
    public EntityFilter entityFilter = EntityFilter.ANY;
    public KillSource killSource = KillSource.ANY_DEATH;
    public List<String> whitelist = new ArrayList<String>();
    public List<String> blacklist = new ArrayList<String>();
}

