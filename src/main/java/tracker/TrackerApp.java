package tracker;

/**
 * Satellite Tracker: simulate a satellite, measure it from 4 stations,
 * find its position, and compare with the truth. Results are printed in the console.
 */
public class TrackerApp {

    // Scenario: 622 km altitude (a = 7000 km), 98 deg inclination, passing over Europe.
    static final double ALTITUDE_KM = 621.863;
    static final double INCLINATION_DEG = 98.0;
    static final double RAAN_DEG = 45.0;       // chosen so the orbit passes over Europe
    static final double DURATION_S = 6 * 3600; // 6 hours
    static final double STEP_S = 10;           // one measurement every 10 s
    static final double NOISE_KM = 0.010;      // 10 m of noise on each range

    public static void main(String[] args) {
        State start = Orbit.circular(ALTITUDE_KM, INCLINATION_DEG, RAAN_DEG);
        double a = start.r().norm();

        // ---- 1. The orbit: check the propagator ----
        System.out.println("=== 1. The orbit ===");
        System.out.printf("Altitude %.0f km, a = %.0f km, speed %.3f km/s, period %.1f min%n",
                ALTITUDE_KM, a, start.v().norm(), Orbit.period(a) / 60);

        // One full period without J2: the satellite must come back to its start, energy unchanged.
        Rk4Propagator twoBody = new Rk4Propagator(false);
        State oneLap = twoBody.propagate(start, Orbit.period(a), 10);
        System.out.printf("After one period: back to the start within %.2f mm, energy error %.1e%n",
                oneLap.r().sub(start.r()).norm() * 1e6,
                Math.abs((oneLap.energy() - start.energy()) / start.energy()));

        // With J2: the orbital plane slowly turns.
        System.out.printf("With J2: the orbital plane turns by %.2f deg/day%n", nodeDriftDegPerDay(start));

        // ---- 2-3. Measurements and trilateration ----
        System.out.println("\n=== 2-3. Measurements and trilateration (noise 10 m, no bias) ===");
        Simulation sim = new Simulation();
        sim.run(start, new Rk4Propagator(true), new RangeSimulator(NOISE_KM, 0, 42), DURATION_S, STEP_S);

        var errors = sim.fixes().stream().mapToDouble(Fix::errorMeters).summaryStatistics();
        System.out.printf("%d range measurements, %d fixes (>= 4 stations at the same time)%n",
                sim.measurements().size(), sim.fixes().size());
        System.out.printf("Position error: mean %.1f m, min %.1f m, max %.1f m%n",
                errors.getAverage(), errors.getMin(), errors.getMax());
    }

    /** How fast the orbital plane turns with J2: direction of the ascending node before and after one day. */
    static double nodeDriftDegPerDay(State start) {
        State end = new Rk4Propagator(true).propagate(start, 86400, 10);
        double d = nodeLongitudeDeg(end) - nodeLongitudeDeg(start);
        if (d > 180) d -= 360;    // keep the difference between -180 and +180 deg
        if (d < -180) d += 360;
        return d;
    }

    /** Direction of the ascending node: n = Z x h, where h = r x v is perpendicular to the orbit. */
    static double nodeLongitudeDeg(State s) {
        Vec3 h = s.r().cross(s.v());
        Vec3 n = new Vec3(0, 0, 1).cross(h);
        return Math.toDegrees(Math.atan2(n.y(), n.x()));
    }
}