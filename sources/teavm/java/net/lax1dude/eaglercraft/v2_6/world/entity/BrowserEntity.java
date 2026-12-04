package net.lax1dude.eaglercraft.v2_6.world.entity;

/**
 * Shared state and lifecycle for browser-simulated world entities.
 *
 * <p>This is the Eaglercraft entity foundation, not a replacement for the
 * full vanilla Entity API. Entity behavior is added by focused subclasses.</p>
 */
public class BrowserEntity {

        public static final class Bounds {
                public final double minX;
                public final double minY;
                public final double minZ;
                public final double maxX;
                public final double maxY;
                public final double maxZ;

                private Bounds(double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ) {
                        this.minX = minX;
                        this.minY = minY;
                        this.minZ = minZ;
                        this.maxX = maxX;
                        this.maxY = maxY;
                        this.maxZ = maxZ;
                }

                public boolean intersects(Bounds other) {
                        return other != null
                                        && this.minX < other.maxX && this.maxX > other.minX
                                        && this.minY < other.maxY && this.maxY > other.minY
                                        && this.minZ < other.maxZ && this.maxZ > other.minZ;
                }
        }

        private final String typeId;
        private final float width;
        private final float height;

        private int id = -1;
        private int tickCount;
        private boolean removed;

        private double x;
        private double y;
        private double z;
        private double xo;
        private double yo;
        private double zo;
        private float yRot;
        private float xRot;
        private float yRotO;
        private float xRotO;
        private Bounds bounds;

        public BrowserEntity(String typeId, float width, float height) {
                if (typeId == null || typeId.isEmpty()) {
                        throw new IllegalArgumentException("Entity type id must not be empty");
                }
                if (!(width > 0.0F) || !(height > 0.0F)
                                || Float.isNaN(width) || Float.isInfinite(width)
                                || Float.isNaN(height) || Float.isInfinite(height)) {
                        throw new IllegalArgumentException("Entity dimensions must be finite and positive");
                }
                this.typeId = typeId;
                this.width = width;
                this.height = height;
                setPos(0.0D, 0.0D, 0.0D);
                absSnapTo(0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
        }

        public void tick() {
                if (this.removed) {
                        return;
                }
                this.xo = this.x;
                this.yo = this.y;
                this.zo = this.z;
                this.yRotO = this.yRot;
                this.xRotO = this.xRot;
                this.tickCount++;
                tickEntity();
        }

        protected void tickEntity() {
        }

        public void setPos(double x, double y, double z) {
                this.x = clampHorizontal(x);
                this.y = y;
                this.z = clampHorizontal(z);
                makeBoundingBox();
        }

        public void absSnapTo(double x, double y, double z, float yRot, float xRot) {
                setPos(x, y, z);
                this.xo = this.x;
                this.yo = this.y;
                this.zo = this.z;
                setRotation(yRot, xRot);
                this.yRotO = this.yRot;
                this.xRotO = this.xRot;
        }

        public void setRotation(float yRot, float xRot) {
                this.yRot = yRot % 360.0F;
                this.xRot = Math.max(-90.0F, Math.min(90.0F, xRot)) % 360.0F;
        }

        private static double clampHorizontal(double value) {
                return Math.max(-3.0E7D, Math.min(3.0E7D, value));
        }

        private void makeBoundingBox() {
                double halfWidth = (double) (this.width / 2.0F);
                this.bounds = new Bounds(this.x - halfWidth, this.y, this.z - halfWidth,
                                this.x + halfWidth, this.y + (double) this.height,
                                this.z + halfWidth);
        }

        public void assignId(int id) {
                if (id < 0 || this.id >= 0) {
                        throw new IllegalStateException("Entity id is invalid or already assigned");
                }
                this.id = id;
        }

        public void remove() {
                this.removed = true;
        }

        public boolean isRemoved() {
                return this.removed;
        }

        public String getTypeId() {
                return this.typeId;
        }

        public int getId() {
                return this.id;
        }

        public int getTickCount() {
                return this.tickCount;
        }

        public float getBbWidth() {
                return this.width;
        }

        public float getBbHeight() {
                return this.height;
        }

        public Bounds getBoundingBox() {
                return this.bounds;
        }

        public double getX() {
                return this.x;
        }

        public double getY() {
                return this.y;
        }

        public double getZ() {
                return this.z;
        }

        public double getXOld() {
                return this.xo;
        }

        public double getYOld() {
                return this.yo;
        }

        public double getZOld() {
                return this.zo;
        }

        public float getYRot() {
                return this.yRot;
        }

        public float getXRot() {
                return this.xRot;
        }

        public float getYRotOld() {
                return this.yRotO;
        }

        public float getXRotOld() {
                return this.xRotO;
        }
}
