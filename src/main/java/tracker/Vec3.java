package tracker;

/** Vecteur 3D immuable (unités : km, km/s). */
public record Vec3(double x, double y, double z) {
 public static final Vec3 ZERO = new Vec3(0, 0, 0);
 public Vec3 add(Vec3 o) { return new Vec3(x + o.x, y + o.y, z + o.z); }
 public Vec3 sub(Vec3 o) { return new Vec3(x - o.x, y - o.y, z - o.z); }
 public Vec3 scale(double k) { return new Vec3(k * x, k * y, k * z); }
 public double dot(Vec3 o) { return x * o.x + y * o.y + z * o.z; }
 public Vec3 cross(Vec3 o) {
 return new Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x);
 }
 public double norm() { return Math.sqrt(dot(this)); }
 public Vec3 unit() { return scale(1.0 / norm()); }
 /** Rotation around z axis wit (a) angle (rad). */
 public Vec3 rotZ(double a) {
 double c = Math.cos(a), s = Math.sin(a);
 return new Vec3(c * x - s * y, s * x + c * y, z);
 }
 /** Rotation around x axis wit (a) angle (rad). */
 public Vec3 rotX(double a) {
 double c = Math.cos(a), s = Math.sin(a);
 return new Vec3(x, c * y - s * z, s * y + c * z);
 }
}

