package tracker;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks the station and measurement code on simple cases where the answer is obvious. */
class MeasurementTest {

    /**
     * We place a fake satellite exactly above Toulouse, where we know the answers in advance:
     * the station must see it straight up (90 deg elevation), and its distance must be
     * the satellite's altitude (7000 km from the Earth's centre - the Earth's radius).
     */
    @Test
    void satelliteStraightAboveHasNinetyDegreesElevation() {
        Station toulouse = new Station("Toulouse", 43.60, 1.44);

        // Fake satellite position (not from RK4): same direction as Toulouse
        // ("straight up" from the station), but 7000 km from the Earth's centre.
        // unit() gives the direction (length 1), scale(7000) sets the length to 7000 km.
        Vec3 satelliteAbove = toulouse.positionEci(0).unit().scale(7000);

        // Seen from Toulouse, the satellite must be straight up...
        assertEquals(90, toulouse.elevationDeg(satelliteAbove, 0), 1e-6);

        // ...and its distance must be its altitude: 7000 - 6378.137 = 621.863 km.
        assertEquals(7000 - Constants.R_EARTH, toulouse.range(satelliteAbove, 0), 1e-9);
    }
}