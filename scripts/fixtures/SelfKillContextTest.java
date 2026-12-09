package top.meali.notkillable;

/** Standalone regression test for the command-kill context. */
public final class SelfKillContextTest {
    public static void main(String[] args) {
        Object outer = new Object();
        Object inner = new Object();

        SelfKillContext.runCommand(outer, false, () -> {
            assertState(outer, true, false, "outer");
            SelfKillContext.runCommand(inner, true, () -> {
                assertState(inner, true, true, "inner");
            });
            assertState(outer, true, false, "nested restore");
        });

        assertState(outer, false, false, "outer cleanup");
        assertState(inner, false, false, "inner cleanup");

        try {
            SelfKillContext.runCommand(outer, false, () -> {
                throw new IllegalStateException("expected");
            });
            throw new AssertionError("exception was not propagated");
        } catch (IllegalStateException expected) {
            assertState(outer, false, false, "exception cleanup");
        }

        System.out.println("SelfKillContext test passed");
    }

    private static void assertState(Object target, boolean commandKill, boolean selfKillAllowed, String label) {
        if (SelfKillContext.isCommandKill(target) != commandKill) {
            throw new AssertionError(label + ": command kill state mismatch");
        }
        if (SelfKillContext.isSelfKillAllowed(target) != selfKillAllowed) {
            throw new AssertionError(label + ": self-kill permission mismatch");
        }
        if (SelfKillContext.isAllowed(target) != selfKillAllowed) {
            throw new AssertionError(label + ": compatibility alias mismatch");
        }
    }
}
