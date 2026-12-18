package tracker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simulates what the stations would measure, like real sensors:
 * measured range = true range + Gaussian noise + optional bias.
 * A station only measures when it sees the satellite high enough in its sky.
 */
public class RangeSimulator {

    /**
     * One measured distance between a station and the satellite, at time t (s).
     * Example: (Toulouse, 6570 s, 931.749 km).
     * Nested here because it is what this simulator produces.
     */
    public record RangeMeasurement(Station station, double t, double range) {}

    /** Below 10 deg the signal crosses too much atmosphere: real stations ignore it. */
    public static final double MIN_ELEVATION_DEG = 10.0;

    private final double noiseSigmaKm;  // size of the random error (standard deviation), e.g. 0.010 km = 10 m
    private final double biasKm;        // constant error added to every measurement (0 = no bias)
    private final Random random;        // random number generator for the noise

    /**
     * @param noiseSigmaKm noise standard deviation (km): about 68% of errors are smaller than this
     * @param biasKm       constant error (km), the same for every station and every time
     * @param seed         fixed seed: the same random noise on every run, so results are reproducible
     */
    public RangeSimulator(double noiseSigmaKm, double biasKm, long seed) {
        this.noiseSigmaKm = noiseSigmaKm;
        this.biasKm = biasKm;
        this.random = new Random(seed);
    }

    /**
     * Measurements from every station that sees the satellite at time t.
     *
     * @param stations the ground stations
     * @param satEci   true satellite position (km), from the propagator
     * @param t        time (s)
     * @return one measurement per visible station (empty list if nobody sees it)
     */
    public List<RangeMeasurement> measure(List<Station> stations, Vec3 satEci, double t) {
        List<RangeMeasurement> out = new ArrayList<>();
        for (Station s : stations) {
            // Visibility filter: only stations that see the satellite at least 10 deg above the horizon.
            if (s.elevationDeg(satEci, t) >= MIN_ELEVATION_DEG) {
                double trueRange = s.range(satEci, t);                     // measurement model h(x)
                double noise = noiseSigmaKm * random.nextGaussian();       // new random error each time
                double measured = trueRange + biasKm + noise;              // what the sensor "reports"
                out.add(new RangeMeasurement(s, t, measured));
            }
        }
        return out;
    }
}