package com.acme.gym.host;

/** In 1.4.0 the ordinary service stop does not invoke tearDown; close the owned listener too. */
public final class ClosingWebAdminService extends com.telamin.mongoose.plugin.svc.adminweb.WebAdminService {
    @Override public void stop() {
        super.stop();
        super.tearDown();
    }
}
