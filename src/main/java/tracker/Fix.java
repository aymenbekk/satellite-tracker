package tracker;

/**
 * One position found by trilateration, kept together with the truth to measure the error.
 *
 * @param t            time of the measurements (s)
 * @param truth        true satellite position from RK4 (km) - used only for evaluation
 * @param estimate     position found from the measured ranges (km)
 * @param stationsUsed number of stations that measured at that moment (at least 4)
 */
public record Fix(double t, Vec3 truth, Vec3 estimate, int stationsUsed) {

    /** Distance between the estimate and the truth, in metres (km x 1000). */
    public double errorMeters() {
        return estimate.sub(truth).norm() * 1000;
    }
}