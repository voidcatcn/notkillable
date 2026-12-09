package top.meali.notkillable;

/** Re-entrant per-thread marker for command-triggered kill detection. */
public final class SelfKillContext {
    private static final ThreadLocal<KillRequest> CURRENT = new ThreadLocal<KillRequest>();

    private SelfKillContext() {
    }

    public static void runCommand(Object target, boolean selfKillAllowed, Runnable action) {
        KillRequest previous = CURRENT.get();
        CURRENT.set(new KillRequest(target, selfKillAllowed));
        try {
            action.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static void runAllowed(Object target, Runnable action) {
        runCommand(target, true, action);
    }

    /** True while the current command is killing this exact target. */
    public static boolean isCommandKill(Object target) {
        KillRequest request = CURRENT.get();
        return request != null && request.target == target;
    }

    /** True only when this exact command kill is an allowed self-kill. */
    public static boolean isSelfKillAllowed(Object target) {
        KillRequest request = CURRENT.get();
        return request != null && request.target == target && request.selfKillAllowed;
    }

    /** Backwards-compatible alias used by the Fabric kill mixin. */
    public static boolean isAllowed(Object target) {
        return isSelfKillAllowed(target);
    }

    private static final class KillRequest {
        private final Object target;
        private final boolean selfKillAllowed;

        private KillRequest(Object target, boolean selfKillAllowed) {
            this.target = target;
            this.selfKillAllowed = selfKillAllowed;
        }
    }
}
