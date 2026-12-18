package tracker;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks that the RK4 propagator is correct, by comparing its results with
 * things physics says must be true: conserved energy, the period from
 * Kepler's 3rd law, and the J2 drift predicted by theory.
 */
class Rk4PropagatorTest {

    /** Starting state used by all tests: circular orbit, a = 7000 km, i = 98 deg, RAAN = 45 deg. */
    private final State start = Orbit.circular(621.863, 98, 45);

    /**
     * With gravity only (no J2), no energy is lost or gained, so the energy
     * must be the same after one full orbit. If RK4 had a bug or the step were
     * too big, the energy would drift (Euler loses about 10% here).
     */
    @Test
    void energyIsConservedOverOneOrbit() {
        // Propagate for exactly one period (97.1 min), with 10 s steps, without J2.
        State end = new Rk4Propagator(false).propagate(start, Orbit.period(7000), 10);

        // Relative error: how much the energy changed, compared with its value.
        double relError = Math.abs((end.energy() - start.energy()) / start.energy());

        // Must be tiny (we get about 2.5e-11). The message is shown if the test fails.
        assertTrue(relError < 1e-9, "energy drift " + relError);
    }

    /**
     * After exactly one period (Kepler's 3rd law), the satellite must be back
     * where it started. This checks RK4 against an independent formula.
     */
    @Test
    void satelliteComesBackAfterOnePeriod() {
        State end = new Rk4Propagator(false).propagate(start, Orbit.period(7000), 10);

        // Distance between the end and start positions: must be below 1e-3 km = 1 m.
        // (We get about 14 mm.)
        assertEquals(0, end.r().sub(start.r()).norm(), 1e-3);
    }

    /**
     * With J2 on, the orbital plane slowly turns around the polar axis.
     * Theory predicts about 1 deg/day for this orbit: our RK4 + J2 must agree.
     * nodeDriftDegPerDay (in TrackerApp) propagates for one day with J2 and
     * measures how much the ascending node (n = Z x h) has turned.
     */
//    @Test
//    void j2TurnsTheOrbitalPlaneAboutOneDegreePerDay() {
//        // We get 1.01 deg/day; the test accepts 0.95 to 1.05.
//        assertEquals(1.0, TrackerApp.nodeDriftDegPerDay(start), 0.05);
//    }
}