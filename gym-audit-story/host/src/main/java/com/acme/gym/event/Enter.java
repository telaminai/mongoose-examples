package com.acme.gym.event;

/** ENTER <memberId>: a tap at the door to go in. */
public record Enter(String memberId) {}
