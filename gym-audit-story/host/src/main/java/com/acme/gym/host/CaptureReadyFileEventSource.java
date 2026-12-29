package com.acme.gym.host;

/** The sample file must not be consumed before its initial audit capture is installed.
 * The launcher opens this gate after checking capture readiness with a deadline.
 * It is an initial-start gate, not a guarantee against capture failure later in the run. */
public final class CaptureReadyFileEventSource extends com.telamin.mongoose.connector.file.FileEventSource {
    private volatile boolean ready;
    public void permitRead() { ready = true; }
    @Override public int doWork() { return ready ? super.doWork() : 0; }
}
