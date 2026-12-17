package io.aster.skywarp;

/** No Minecraft classes needed: exercise classification, causality and timeout. */
public final class WarpOutcomeTrackerTest {
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }

    public static void main(String[] args) {
        WarpOutcomeTracker tracker = new WarpOutcomeTracker();
        Object world = new Object();
        tracker.begin("mines", world, 0, 80, 0, 1000);
        check(tracker.serverMessage("You haven't unlocked this fast travel destination!", 1050)
                .result() == WarpOutcomeTracker.Result.NOT_UNLOCKED, "locked reply recognized");
        check(!tracker.isPending(), "failure clears pending");
        check(tracker.serverMessage("You haven't unlocked this fast travel destination!", 1060) == null,
                "unrelated message does not update state");

        tracker.begin("mines", world, 0, 80, 0, 1000);
        check(tracker.serverMessage("Warping to server mini73...", 1100) == null,
                "progress message is not success");
        check(tracker.tick(world, 2, 80, 0, 1150) == null, "ordinary movement ignored");
        check(tracker.tick(world, 3, 80, 0, 1200) == null, "small movement ignored");
        check(tracker.tick(world, 80, 80, 0, 1250).result() == WarpOutcomeTracker.Result.SUCCESS,
                "large position jump confirms success");

        tracker.begin("jungle", world, 0, 80, 0, 1000);
        check(tracker.tick(new Object(), 0, 80, 0, 1100).result() == WarpOutcomeTracker.Result.SUCCESS,
                "world transition confirms success");

        tracker.begin("jungle", world, 0, 80, 0, 1000);
        check(tracker.serverMessage("Successfully warped to Jungle Island!", 1030)
                .result() == WarpOutcomeTracker.Result.SUCCESS, "explicit server success");

        tracker.begin("jungle", world, 0, 80, 0, 1000);
        check(tracker.serverMessage("You haven't unlocked this area yet!", 1100) == null,
                "unrelated garden/plot error ignored");
        check(tracker.serverMessage("Warp not unlocked", 1101)
                .result() == WarpOutcomeTracker.Result.NOT_UNLOCKED,
                "alternate denial recognized");

        tracker.begin("castle", world, 0, 80, 0, 1000);
        check(tracker.tick(world, 1, 80, 1, 14000) == null, "timeout not a success");
        check(!tracker.isPending(), "timeout clears pending");
        tracker.begin("castle", world, 0, 80, 0, 1000);
        tracker.cancel();
        check(tracker.tick(new Object(), 0, 80, 0, 1100) == null,
                "disconnect cancellation does not confirm success");
        WarpState state = new WarpState();
        Destination d = DestinationCatalog.BY_ID.get("mines");
        check(state.get(d).availability == WarpState.Availability.UNKNOWN, "initial state unknown");
        check(state.applyAutomaticResult(d, WarpOutcomeTracker.Result.NOT_UNLOCKED),
                "unknown becomes locked on server denial");
        check(state.get(d).availability == WarpState.Availability.LOCKED, "denial result locked");
        check(!state.applyAutomaticResult(d, WarpOutcomeTracker.Result.NOT_UNLOCKED),
                "locked remains locked on repeated denial");
        check(state.applyAutomaticResult(d, WarpOutcomeTracker.Result.SUCCESS),
                "locked becomes available on confirmed success");
        check(state.get(d).availability == WarpState.Availability.AVAILABLE, "success result available");
        check(!state.applyAutomaticResult(d, WarpOutcomeTracker.Result.NOT_UNLOCKED),
                "denial does not overwrite previously available");
        Destination disabled = DestinationCatalog.BY_ID.get("wasteland");
        check(!state.applyAutomaticResult(disabled, WarpOutcomeTracker.Result.SUCCESS),
                "disabled mark is left alone");
        System.out.println("WARP OUTCOME TEST PASS");
    }
}
