package com.morecallback;

public final class MobEffectImmuneLogic {
    private MobEffectImmuneLogic() {
    }

    public static Decision resolve(boolean forceApply, boolean immune, boolean originalAllowed) {
        if (forceApply) {
            return Decision.FORCE_APPLY;
        }
        if (immune) {
            return Decision.DENY;
        }
        return originalAllowed ? Decision.ALLOW : Decision.DENY;
    }

    public enum Decision {
        ALLOW,
        DENY,
        FORCE_APPLY
    }
}
