package tracker;

/** The state of a satellite: position r (km) and velocity v (km/s), in the inertial frame (ECI). */
public record State(Vec3 r, Vec3 v) {
 /** Energy per kilogram: v^2/2 - mu/r. Constant in two-body motion, so a good test. */
 public double energy() {
 return v.dot(v) / 2 - Constants.MU / r.norm();
 }
 
}