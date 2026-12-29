package com.acme.gym.host;

import com.telamin.mongoose.plugin.connector.file.LineMapper;

/** The feed's valueMapper: one record(...) per text line type, one json(...) per JSON line type; anything else becomes Rejected(line). */
public class AppLineMapper extends LineMapper {
    public AppLineMapper() {
        record("JOIN", 3, f -> new com.acme.gym.event.Join(f[1], f[2]));    // JOIN m1 DEMO-A
        record("PAY", 2, f -> new com.acme.gym.event.Pay(f[1]));            // PAY m1
        record("ENTER", 2, f -> new com.acme.gym.event.Enter(f[1]));        // ENTER m1
        record("LEAVE", 2, f -> new com.acme.gym.event.Leave(f[1]));        // LEAVE m1
    }

}
