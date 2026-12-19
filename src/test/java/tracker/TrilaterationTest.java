package tracker;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import tracker.RangeSimulator.RangeMeasurement;

import static org.junit.jupiter.api.Assertions.*;

/** Checks that trilateration finds the position from the stations' distances. */
class TrilaterationTest {

    /** The 4 stations of the project (Simulation.STATIONS only exists from step 5). */
    private final List<Station> stations = List.of(
            new Station("Toulouse", 43.60, 1.44),
            new Station("Madrid", 40.42, -3.70),
            new Station("Paris", 48.86, 2.35),
            new Station("Rome", 41.90, 12.50));

    /**
     * Fake satellite position (not from RK4): 600 km above a point in southern France
     * (45 deg N, 3 deg E), at t = 0. A point above all 4 stations, like a real pass.
     */
    private final Vec3 sat = new Station("above", 45.0, 3.0).positionEci(0)
            .unit().scale(Constants.R_EARTH + 600);

    /**
     * Without noise, the measured distances are exact,
     * so trilateration must find the exact position (within 1 mm).
     */
    @Test
    void findsTheExactPositionWithoutNoise() {
        // Perfect measurements: each range is the true distance, no noise, no bias.
        List<RangeMeasurement> ms = new ArrayList<>();
        for (Station s : stations) {
            ms.add(new RangeMeasurement(s, 0, s.range(sat, 0)));
        }

        // Start from the usual guess (700 km above the middle of the stations), not from the truth.
        Vec3 found = Trilateration.solve(ms, Trilateration.startingGuess(ms));

        // Distance between the position found and the true one: below 1e-6 km = 1 mm.
        assertEquals(0, found.sub(sat).norm(), 1e-6);
    }

    /** With only 3 ranges the answer is not unique: solve must refuse. */
    @Test
    void refusesFewerThanFourRanges() {
        List<RangeMeasurement> ms = new ArrayList<>();
        for (Station s : stations.subList(0, 3)) {     // only the first 3 stations
            ms.add(new RangeMeasurement(s, 0, s.range(sat, 0)));
        }

        // solve must throw an IllegalArgumentException.
        assertThrows(IllegalArgumentException.class,
                () -> Trilateration.solve(ms, Trilateration.startingGuess(ms)));
    }
}