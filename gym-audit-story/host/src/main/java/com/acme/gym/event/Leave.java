package com.acme.gym.event;

/** LEAVE <memberId>: a member goes out. */
public record Leave(String memberId) {}
