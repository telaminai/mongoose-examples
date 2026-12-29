package com.acme.gym.node;

import com.acme.gym.event.Leave;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.audit.EventLogNode;

/** How many people are inside, against a capacity of two. */
// docs:start gym-v1-occupancy
public class Occupancy extends EventLogNode {

    public static final int CAPACITY = 2;
    private transient int inside;

    @OnEventHandler
    public boolean onLeave(Leave leave) {
        if (inside > 0) inside--;
        auditLog.info("member", leave.memberId()).info("inside", inside);
        return true;
    }

    public boolean full() { return inside >= CAPACITY; }

    public void admit() { inside++; }

    public int inside() { return inside; }
}
// docs:end gym-v1-occupancy
