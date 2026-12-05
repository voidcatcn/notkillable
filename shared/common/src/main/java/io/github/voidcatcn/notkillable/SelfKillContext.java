package io.github.voidcatcn.notkillable;

/** Re-entrant per-thread marker for the one target allowed to die from a self /kill. */
public final class SelfKillContext {
    private static final ThreadLocal<Object> ALLOWED_TARGET = new ThreadLocal<Object>();

    private SelfKillContext() {
    }

    public static void runAllowed(Object target, Runnable action) {
        Object previous = ALLOWED_TARGET.get();
        ALLOWED_TARGET.set(target);
        try {
            action.run();
        } finally {
            if (previous == null) {
                ALLOWED_TARGET.remove();
            } else {
                ALLOWED_TARGET.set(previous);
            }
        }
    }

    public static boolean isAllowed(Object target) {
        return ALLOWED_TARGET.get() == target;
    }
}
