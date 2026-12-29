package com.acme.gym.event;

/** PAY <memberId>: the member has paid. */
public record Pay(String memberId) {}
