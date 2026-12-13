package com.morecallback;

public final class MobEffectHighPriorityLogic {
    private MobEffectHighPriorityLogic() {
    }

    public static Decision resolve(boolean forceApply) {
        return forceApply ? Decision.FORCE_APPLY : Decision.PASS_THROUGH;
    }

    public enum Decision {
        FORCE_APPLY,
        PASS_THROUGH
    }
}
