package com.telamin.mongoose.example.yaml.loader;

import com.telamin.fluxtion.runtime.node.ObjectEventHandlerNode;

/**
 * Event handler instantiated from log-processor.yaml by svc-loader-yaml.
 *
 * <p>{@code prefix} is injected via SnakeYAML bean-setter — the YAML's
 * {@code prefix: "..."} entry under the {@code logHandler} node ends up here.
 */
public class YamlLogHandler extends ObjectEventHandlerNode {

    public static final String FEED_NAME = "yamlLoader";

    private volatile boolean started;
    public boolean isStarted() { return started; }
    @Override public void start() { super.start(); started = true; }

    private volatile int received;
    public int getReceived() { return received; }

    private String prefix = "YAML-LOADED-HANDLER:";

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    @Override
    protected boolean handleEvent(Object event) {
        if (!(event instanceof String)) return false;
        System.out.println(prefix + " " + event);
        received++;
        return true;
    }
}
