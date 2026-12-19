package tracker;

import java.util.List;

import tracker.RangeSimulator.RangeMeasurement;

/**
 * Finds the satellite's position from distances measured by known stations
 * (a triangulated measurement), with the Gauss-Newton method:
 * guess, compare, correct, repeat.
 * It never uses the true position: only the measured distances.
 */
public final class Trilateration {
    private Trilateration() {}

    /** Safety limit: stop after 20 rounds even if not converged. */
    public static final int MAX_ITERATIONS = 20;

    /** Converged when the correction is smaller than 1e-6 km = 1 mm. */
    public static final double TOLERANCE_KM = 1e-6;

    /**
     * @param measurements at least 4 ranges taken at the same time t
     * @param guess        starting point, roughly above the stations (not the truth)
     * @return the position that best fits all the distances (km, ECI)
     */
    public static Vec3 solve(List<RangeMeasurement> measurements, Vec3 guess) {
        // With fewer than 4 distances, the answer is not unique.
        if (measurements.size() < 4) {
            throw new IllegalArgumentException("Need at least 4 ranges, got " + measurements.size());
        }

        Vec3 x = guess;   // current estimate of the position

        //each round we are applying Gauss-Newton 
        for (int it = 0; it < MAX_ITERATIONS; it++) {
            // Build the small 3x3 system (H^T H) dx = H^T res, adding one station at a time.
            double[][] A = new double[3][3];   // H^T H
            double[] b = new double[3];        // H^T res

            //this loop calculates the matrices we are going to use (the guess changes each iteration)
            for (RangeMeasurement m : measurements) {
                Vec3 st = m.station().positionEci(m.t());      // where the station is at that moment

                Vec3 diff = x.sub(st);                          // arrow station -> current guess
                double predicted = diff.norm();                 // distance the station WOULD measure
                double residual = m.range() - predicted;        // measured - predicted: how wrong the guess is

                // One row of the Jacobian H: the unit vector station -> guess.
                // Moving the guess along it changes this distance the most.
                Vec3 u = diff.unit();
                double[] row = {u.x(), u.y(), u.z()};

                // Add this station's contribution to A and b.
                for (int i = 0; i < 3; i++) {
                    b[i] += row[i] * residual;
                    for (int j = 0; j < 3; j++) {
                        A[i][j] += row[i] * row[j];
                    }
                }
            }

            // Solve for the correction dx and move the guess.
            double[] dx = solve3x3(A, b);
            x = x.add(new Vec3(dx[0], dx[1], dx[2]));

            // Stop when the correction is tiny: the guess no longer moves.
            double correction = Math.sqrt(dx[0] * dx[0] + dx[1] * dx[1] + dx[2] * dx[2]);
            if (correction < TOLERANCE_KM) {
                return x;   // converged
            }
        }
        return x;   // not converged after MAX_ITERATIONS (does not happen in this project)
    }

    /**
     * Solves the 3x3 linear system A x = b with Cramer's rule:
     * each unknown = det(A with one column replaced by b) / det(A).
     */
    static double[] solve3x3(double[][] A, double[] b) {
        double det = det3(A);
        // det close to 0: the stations' directions are too similar, the position cannot be found.
        if (Math.abs(det) < 1e-12) {
            throw new IllegalStateException("Geometry too poor: system is singular");
        }

        double[] x = new double[3];
        for (int c = 0; c < 3; c++) {
            // Copy A, replacing column c by b.
            double[][] M = new double[3][3];
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    M[i][j] = (j == c) ? b[i] : A[i][j];
                }
            }
            x[c] = det3(M) / det;
        }
        return x;
    }
    
    /**
     * Starting point for Gauss-Newton: 700 km above the middle of the stations.
     * Uses only the stations (known), never the true satellite position.
     */
    public static Vec3 startingGuess(List<RangeMeasurement> ms) {
        Vec3 sum = Vec3.ZERO;
        for (RangeMeasurement m : ms) {
            sum = sum.add(m.station().positionEci(m.t()));   // add the station vectors
        }
        return sum.unit().scale(Constants.R_EARTH + 700);    // that direction, 700 km above the ground
    }

    /** Determinant of a 3x3 matrix (standard formula). */
    private static double det3(double[][] m) {
        return m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1])
             - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
             + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
    }
}