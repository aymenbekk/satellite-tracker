package tracker;

public final class Constants {
	 private Constants() {}
	 /** Earth's gravitational parameter mu = G * M_Earth (km^3/s^2). */
	 public static final double MU = 398600.4418;
	 /** Earth's equatorial radius (km). */
	 public static final double R_EARTH = 6378.137;
	 /** Earth's flattening coefficient J2 (no unit). */
	 public static final double J2 = 1.08262668e-3;
	 /** Earth's rotation rate (rad/s): one turn in 23 h 56 min 4 s. */
	 public static final double OMEGA_EARTH = 7.2921159e-5;
}
