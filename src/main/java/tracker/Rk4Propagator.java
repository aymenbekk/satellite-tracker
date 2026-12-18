package tracker;

/**
 * Moves a satellite forward in time, step by step, with the Runge-Kutta 4 method.
 *
 * The state is (r, v): position and velocity. Two rules make it change:
 *   - the position changes because of the velocity:  dr/dt = v
 *   - the velocity changes because of the acceleration (gravity):  dv/dt = a(r)
 * There is no exact formula for the trajectory (especially with J2), so we
 * advance in small time steps h and compute the new state at each step.
 */
public class Rk4Propagator {

    /** true: gravity + Earth flattening (J2). false: gravity only (two-body model). */
    private final boolean useJ2;

    /** @param useJ2 true to add the effect of the Earth's flattening (J2) */
    public Rk4Propagator(boolean useJ2) {
        this.useJ2 = useJ2;
    }

    /**
     * Acceleration of the satellite at position r (km/s^2).
     * Main gravity: a = -mu r / |r|^3, read as strength mu/|r|^2 times direction -r/|r|
     * (towards the Earth's centre). If J2 is on, a small extra pull is added.
     */
    public Vec3 acceleration(Vec3 r) {
        double d = r.norm();                                   // distance to the Earth's centre (km)

        // Main gravity: points to the centre, 4 times weaker when the distance doubles.
        Vec3 a = r.scale(-Constants.MU / (d * d * d));

        if (useJ2) {
            // Strength of the J2 effect: fades very fast with distance (1/|r|^5 here).
            double k = 1.5 * Constants.J2 * Constants.MU
                     * Constants.R_EARTH * Constants.R_EARTH / Math.pow(d, 5);

            // 5 z^2 / |r|^2: depends on how far the satellite is above or below the equator
            // (0 on the equator, 5 over a pole). The bulge pulls differently depending on it.
            double f = 5 * r.z() * r.z() / (d * d);

            // Standard J2 acceleration formula, added to the main gravity.
            a = a.add(new Vec3(k * r.x() * (f - 1),
                               k * r.y() * (f - 1),
                               k * r.z() * (f - 3)));
        }
        return a;
    }

    /**
     * One RK4 step: computes the state h seconds later.
     * We compute the slope (how fast r and v change) 4 times: at the start,
     * twice in the middle, at the end. Then we move with their weighted
     * average (1-2-2-1), which follows the curved orbit much better than Euler.
     * For each slope: the "r" part is a velocity, the "v" part is an acceleration.
     */
    public State step(State s, double h) {
        // k1: slope at the start of the step.
        Vec3 k1r = s.v();
        Vec3 k1v = acceleration(s.r());

        // k2: go half a step forward using k1, compute the slope in the middle.
        Vec3 k2r = s.v().add(k1v.scale(h / 2));
        Vec3 k2v = acceleration(s.r().add(k1r.scale(h / 2)));

        // k3: go half a step forward again, this time using k2 (a better slope),
        // and compute the slope in the middle once more.
        Vec3 k3r = s.v().add(k2v.scale(h / 2));
        Vec3 k3v = acceleration(s.r().add(k2r.scale(h / 2)));

        // k4: go a full step forward using k3, compute the slope at the end.
        Vec3 k4r = s.v().add(k3v.scale(h));
        Vec3 k4v = acceleration(s.r().add(k3r.scale(h)));

        // Weighted average (k1 + 2 k2 + 2 k3 + k4) / 6: the middle slopes count double.
        // New state = old state + h x average slope.
        Vec3 r = s.r().add(k1r.add(k2r.scale(2)).add(k3r.scale(2)).add(k4r).scale(h / 6));
        Vec3 v = s.v().add(k1v.add(k2v.scale(2)).add(k3v.scale(2)).add(k4v).scale(h / 6));

        return new State(r, v);
    }

    /**
     * Moves the state forward by a whole duration (s), by repeating RK4 steps.
     * The duration is split into n equal steps of at most h seconds, so we land
     * exactly on the requested time (e.g. 5828 s with h = 10 s -> 583 steps of 9.997 s).
     */
    public State propagate(State s, double duration, double h) {
        int n = (int) Math.ceil(duration / h);   // number of steps (rounded up)
        double dt = duration / n;                // exact step size, slightly <= h
        for (int k = 0; k < n; k++) {
            s = step(s, dt);                     // each new state is the start of the next step
        }
        return s;
    }
}
