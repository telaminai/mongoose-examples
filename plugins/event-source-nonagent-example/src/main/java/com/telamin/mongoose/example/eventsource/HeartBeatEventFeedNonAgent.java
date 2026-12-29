/*
 * SPDX-FileCopyrightText: © 2025 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package com.telamin.mongoose.example.eventsource;

import com.telamin.fluxtion.runtime.annotations.Start;
import com.telamin.mongoose.service.extension.AbstractEventSourceService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HeartBeatEventFeedNonAgent extends AbstractEventSourceService<HeartbeatEvent> {


    private ScheduledExecutorService executorService;

    public HeartBeatEventFeedNonAgent() {
        super("HeartBeatService-NonAgent");
    }

    @Override
    public void start() {
        executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.scheduleAtFixedRate(this::heartbeat, 1, 1, TimeUnit.SECONDS);
    }

    private void heartbeat() {
        var heartbeatEvent = new HeartbeatEvent();
        heartbeatEvent.setTimestamp(System.nanoTime());
        System.out.println("publish " +heartbeatEvent);
        output.publish(heartbeatEvent);
    }
    @Override
    public void stop() {
        if (executorService != null) {
            executorService.shutdownNow();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Heartbeat publisher did not stop");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while stopping heartbeat publisher", interrupted);
            }
        }
    }
}