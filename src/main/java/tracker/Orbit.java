package tracker;

public final class Orbit {
	 private Orbit() {}
	 /**
	 * Circular orbit, satellite starting at the ascending node (crossing the equator going north).
	 *
	 * @param altitudeKm height above the Earth's surface, using the equatorial radius (km)
	 * @param inclinationDeg tilt of the orbital plane relative to the equator (deg)
	 * @param raanDeg direction of the ascending node in the equatorial plane (deg)
	 */
	 public static State circular(double altitudeKm, double inclinationDeg, double raanDeg) {
	 double a = Constants.R_EARTH + altitudeKm;
	 double i = Math.toRadians(inclinationDeg);
	 double raan = Math.toRadians(raanDeg);
	 double speed = Math.sqrt(Constants.MU / a); // circular speed
	 // Position: on the equator, in the direction of the node.
	 Vec3 r = new Vec3(a * Math.cos(raan), a * Math.sin(raan), 0);
	 // Velocity: perpendicular to r, tilted up by the inclination.
	 Vec3 v = new Vec3(-Math.sin(raan) * Math.cos(i),
	 Math.cos(raan) * Math.cos(i),
	 Math.sin(i)).scale(speed);
	 return new State(r, v);
	 }
	 /** Kepler's 3rd law: period T = 2 pi sqrt(a^3 / mu), in seconds. */
	 public static double period(double semiMajorAxisKm) {
	 return 2 * Math.PI * Math.sqrt(Math.pow(semiMajorAxisKm, 3) / Constants.MU);
	 }
}
