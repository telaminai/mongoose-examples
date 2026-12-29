package com.acme.gym.node;

import com.acme.gym.event.Join;
import com.acme.gym.event.Pay;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import java.util.HashMap;
import java.util.Map;

/** Who has joined, with their name, and who has paid. */
public class Members extends EventLogNode {

    private transient Map<String, String> names = new HashMap<>();
    private transient Map<String, Boolean> paid = new HashMap<>();

    @OnEventHandler
    public boolean onJoin(Join join) {
        names.put(join.memberId(), join.name());
        paid.putIfAbsent(join.memberId(), false);
        auditLog.info("member", join.memberId()).info("name", join.name()).info("paid", isPaid(join.memberId()));
        return false;
    }

    @OnEventHandler
    public boolean onPay(Pay pay) {
        boolean known = isMember(pay.memberId());
        if (known) paid.put(pay.memberId(), true);
        auditLog.info("member", pay.memberId()).info("known", known).info("paid", isPaid(pay.memberId()));
        return false;
    }

    public boolean isMember(String memberId) { return names.containsKey(memberId); }

    public boolean isPaid(String memberId) { return paid.getOrDefault(memberId, false); }

    public String name(String memberId) { return names.getOrDefault(memberId, "?"); }
}
