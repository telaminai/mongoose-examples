package com.acme.gym.event;

/** JOIN <memberId> <name>: a person becomes a member (not yet paid). */
public record Join(String memberId, String name) {}
