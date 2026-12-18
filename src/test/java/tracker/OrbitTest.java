package tracker;
import org.junit.jupiter.api.Test;

import tracker.Constants;
import tracker.Orbit;
import tracker.State;
import tracker.Vec3;

import static org.junit.jupiter.api.Assertions.*;
class OrbitTest {
 @Test
 void periodMatchesKeplerThirdLaw() {
 // a = 7000 km -> T = 97.1 min
 assertEquals(97.1, Orbit.period(7000) / 60, 0.05);
 }
 @Test
 void circularOrbitStartsWithTheRightRadiusSpeedAndInclination() {
 State s = Orbit.circular(621.863, 98, 45);
 assertEquals(7000, s.r().norm(), 1e-3);
 assertEquals(Math.sqrt(Constants.MU / 7000), s.v().norm(), 1e-9);
 assertEquals(0, s.r().dot(s.v()), 1e-9); // circular: v perpendicular to r
 Vec3 h = s.r().cross(s.v());
 assertEquals(98, Math.toDegrees(Math.acos(h.z() / h.norm())), 1e-9); // inclination from h
 }
}
