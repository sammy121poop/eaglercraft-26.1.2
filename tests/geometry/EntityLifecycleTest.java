import net.lax1dude.eaglercraft.v2_6.world.entity.BrowserEntity;

public class EntityLifecycleTest {

        private static int failures;

        private static void check(boolean condition, String message) {
                if (!condition) {
                        System.out.println("FAIL: " + message);
                        failures++;
                }
        }

        private static boolean close(double actual, double expected) {
                return Math.abs(actual - expected) < 1.0E-6D;
        }

        private static final class MovingEntity extends BrowserEntity {
                int updates;

                MovingEntity() {
                        super("test:moving", 0.6F, 1.8F);
                }

                @Override
                protected void tickEntity() {
                        this.updates++;
                        setPos(getX() + 1.0D, getY(), getZ());
                }
        }

        public static void main(String[] args) {
                MovingEntity entity = new MovingEntity();
                BrowserEntity.Bounds box = entity.getBoundingBox();
                check(close(box.minX, -0.3D) && close(box.maxX, 0.3D)
                                && close(box.minY, 0.0D) && close(box.maxY, 1.8D)
                                && close(box.minZ, -0.3D) && close(box.maxZ, 0.3D),
                                "bounding box uses centered width and feet-based height");

                entity.setPos(-3.1E7D, -5.0D, 3.1E7D);
                check(close(entity.getX(), -3.0E7D) && close(entity.getY(), -5.0D)
                                && close(entity.getZ(), 3.0E7D),
                                "horizontal position clamps to vanilla world coordinate limits");
                check(close(entity.getBoundingBox().minY, -5.0D),
                                "setPos rebuilds the entity bounds");

                entity.absSnapTo(2.0D, 4.0D, 6.0D, 370.0F, 120.0F);
                check(close(entity.getXOld(), 2.0D) && close(entity.getYOld(), 4.0D)
                                && close(entity.getZOld(), 6.0D)
                                && close(entity.getYRotOld(), 10.0D)
                                && close(entity.getXRotOld(), 90.0D),
                                "absolute snap synchronizes previous transform and clamps pitch");

                entity.tick();
                check(entity.getTickCount() == 1 && entity.updates == 1
                                && close(entity.getXOld(), 2.0D) && close(entity.getX(), 3.0D),
                                "tick captures the previous transform before entity behavior");
                entity.remove();
                entity.tick();
                check(entity.getTickCount() == 1 && entity.updates == 1,
                                "removed entities do not tick");

                BrowserEntity.Bounds left = new BrowserEntity("test:left", 1.0F, 1.0F)
                                .getBoundingBox();
                BrowserEntity touching = new BrowserEntity("test:touching", 1.0F, 1.0F);
                touching.setPos(1.0D, 0.0D, 0.0D);
                check(!left.intersects(touching.getBoundingBox()),
                                "face-touching entity bounds do not intersect");
                touching.setPos(0.99D, 0.0D, 0.0D);
                check(left.intersects(touching.getBoundingBox()),
                                "overlapping entity bounds intersect");

                System.out.println("EntityLifecycleTest: failures=" + failures);
                if (failures > 0) {
                        System.exit(1);
                }
        }
}
