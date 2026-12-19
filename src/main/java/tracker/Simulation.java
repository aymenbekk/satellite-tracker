package tracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tracker.RangeSimulator.RangeMeasurement;

/**
 * Runs the whole scenario, step by step in time:
 * move the satellite (RK4), simulate the stations' measurements,
 * and find a position each time at least 4 stations see the satellite.
 * The true position is kept aside, only to measure the error at the end.
 */
public class Simulation {

    /** The 4 ground stations of the project. */
    public static final List<Station> STATIONS = List.of(
            new Station("Toulouse", 43.60, 1.44),
            new Station("Madrid", 40.42, -3.70),
            new Station("Paris", 48.86, 2.35),
            new Station("Rome", 41.90, 12.50));

    private final List<Fix> fixes = new ArrayList<>();                         // positions found + truth
    private final List<RangeMeasurement> allMeasurements = new ArrayList<>();  // every simulated range
    private final Map<Double, Vec3> truth = new HashMap<>();                   // true position at each time

    public List<Fix> fixes() { return fixes; }
    public List<RangeMeasurement> measurements() { return allMeasurements; }

    /** True satellite position at a simulated time t (only for checking results, never for estimating). */
    public Vec3 truthAt(double t) { return truth.get(t); }

    /**
     * @param start      initial state of the satellite
     * @param propagator RK4, with or without J2
     * @param simulator  noise and bias settings of the measurements
     * @param duration   simulated time (s)
     * @param step       time between two measurement instants (s)
     */
    public void run(State start, Rk4Propagator propagator, RangeSimulator simulator, double duration, double step) {
        State s = start;

        // Integer counter: t = k * step avoids adding up rounding errors (0.1 + 0.1 + ...).
        int steps = (int) Math.round(duration / step);
        for (int k = 0; k <= steps; k++) {
            double t = k * step;

            // Keep the true position aside (for evaluation only).
            truth.put(t, s.r());

            // Step 3: what the stations measure at this moment (only those that see the satellite).
            List<RangeMeasurement> ms = simulator.measure(STATIONS, s.r(), t);
            allMeasurements.addAll(ms);

            // Step 4: if at least 4 stations measured at the same time, find the position.
            // Only the measurements go in: the true position s.r() is NOT used here.
            if (ms.size() >= 4) {
                Vec3 estimate = Trilateration.solve(ms, Trilateration.startingGuess(ms));
                fixes.add(new Fix(t, s.r(), estimate, ms.size()));   // keep truth + estimate to compare
            }

            // Step 2: move the satellite to the next instant.
            s = propagator.propagate(s, step, 10.0);
        }
    }
}