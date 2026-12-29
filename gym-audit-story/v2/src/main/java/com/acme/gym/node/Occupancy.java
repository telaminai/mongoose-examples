package com.acme.gym.node;

import com.acme.gym.event.Leave;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import java.util.LinkedHashSet;
import java.util.Set;

/** Who is inside, against a capacity of two: each person counts once. */
// docs:start gym-v2-occupancy
public class Occupancy extends EventLogNode {

    public static final int CAPACITY = 2;
    private transient Set<String> insideIds = new LinkedHashSet<>();

    @OnEventHandler
    public boolean onLeave(Leave leave) {
        insideIds.remove(leave.memberId());
        auditLog.info("member", leave.memberId()).info("inside", inside());
        return true;
    }

    public boolean full() { return insideIds.size() >= CAPACITY; }

    public boolean isInside(String memberId) { return insideIds.contains(memberId); }

    public void admit(String memberId) { insideIds.add(memberId); }

    public int inside() { return insideIds.size(); }
}
// docs:end gym-v2-occupancy
