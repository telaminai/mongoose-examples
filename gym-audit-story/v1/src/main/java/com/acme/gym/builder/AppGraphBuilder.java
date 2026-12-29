package com.acme.gym.builder;

import com.telamin.fluxtion.builder.compile.config.FluxtionCompilerConfig;
import com.telamin.fluxtion.builder.compile.config.FluxtionGraphBuilder;
import com.telamin.fluxtion.builder.generation.config.EventProcessorConfig;
import com.telamin.fluxtion.runtime.audit.EventLogControlEvent.LogLevel;

// docs:start gym-v1-graph
public class AppGraphBuilder implements FluxtionGraphBuilder {

    @Override
    public void buildGraph(EventProcessorConfig cfg) {
        var members = new com.acme.gym.node.Members(); cfg.addNode(members, "members");
        var occupancy = new com.acme.gym.node.Occupancy(); cfg.addNode(occupancy, "occupancy");
        var door = new com.acme.gym.node.Door(members, occupancy); cfg.addNode(door, "door");
        cfg.addEventAudit(LogLevel.INFO);
    }

    @Override
    public void configureGeneration(FluxtionCompilerConfig cfg) {
        cfg.setClassName("GymProcessor");
        cfg.setPackageName("com.acme.gym.generated");
    }
}
// docs:end gym-v1-graph
