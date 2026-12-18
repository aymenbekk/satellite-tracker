package tracker;

/**
 * A ground station that measures its distance to the satellite.
 *
 * Simplifications: the Earth is a perfect sphere of radius R_EARTH, and it
 * turns about the Z axis (the polar axis) at a constant rate OMEGA_EARTH.
 *
 * Two frames are used:
 *   - ECEF: axes that turn with the Earth. The station never moves there.
 *   - ECI:  fixed axes (pointed at the stars). The satellite is computed there,
 *           and the station turns with the Earth, one full turn per day.
 * At t = 0 the two frames are lined up (Greenwich meridian along the ECI X axis).
 */
public class Station {

    private final String name;                       // e.g. "Toulouse"
    private final double latitudeDeg, longitudeDeg;  // kept for display (map)
    private final Vec3 positionEcef;                 // fixed position, from the Earth's centre (km)

    /**
     * Creates a station from its latitude and longitude, in degrees.
     * Example: Toulouse = 43.60 deg N, 1.44 deg E.
     */
    public Station(String name, double latitudeDeg, double longitudeDeg) {
        this.name = name;
        this.latitudeDeg = latitudeDeg;
        this.longitudeDeg = longitudeDeg;

        // Math.cos and Math.sin need radians.
        double lat = Math.toRadians(latitudeDeg), lon = Math.toRadians(longitudeDeg);
        double R = Constants.R_EARTH;

        // Latitude / longitude -> (x, y, z), a point on the sphere of radius R:
        //   z depends only on the latitude: 0 on the equator, R at the North Pole.
        //   cos(lat) is the distance from the polar axis (biggest on the equator),
        //   and the longitude decides where that point sits around the axis.
        this.positionEcef = new Vec3(R * Math.cos(lat) * Math.cos(lon),
                                     R * Math.cos(lat) * Math.sin(lon),
                                     R * Math.sin(lat));
    }

    public String name() { return name; }
    public double latitudeDeg() { return latitudeDeg; }
    public double longitudeDeg() { return longitudeDeg; }

    /**
     * Where the station is at time t, in the fixed ECI axes (km).
     * The Earth has turned by OMEGA_EARTH * t radians around Z since t = 0,
     * so we rotate the fixed ECEF position by that angle.
     * z does not change: turning around Z does not change the latitude.
     *
     * @param t seconds since the start of the simulation
     */
    public Vec3 positionEci(double t) {
        return positionEcef.rotZ(Constants.OMEGA_EARTH * t);
    }

    /**
     * How high the satellite appears in this station's sky, in degrees:
     * 90 = straight up, 0 = on the horizon, negative = below the horizon (hidden).
     *
     * @param satEci satellite position in ECI (km), from the propagator
     * @param t      time (s), so station and satellite are taken at the same moment
     */
    public double elevationDeg(Vec3 satEci, double t) {
        Vec3 st = positionEci(t);                   // the station at this moment

        // Direction from the station to the satellite (length 1).
        Vec3 lineOfSight = satEci.sub(st).unit();

        // "Straight up" at the station: on a round Earth, it is the direction
        // from the Earth's centre to the station (length 1).
        Vec3 up = st.unit();

        // lineOfSight . up = cos(angle from the vertical) = sin(elevation),
        // because the elevation is measured from the horizon, 90 deg away from the vertical.
        return Math.toDegrees(Math.asin(lineOfSight.dot(up)));
    }

    /**
     * The measurement model h(x) for a range: what this station SHOULD measure
     * if the satellite were at satEci at time t (km).
     * It is the length of rho = sat - station, the arrow from the station to the satellite.
     * RangeSimulator adds noise and bias to this value to make a "measured" range.
     */
    public double range(Vec3 satEci, double t) {
        return satEci.sub(positionEci(t)).norm();
    }
}