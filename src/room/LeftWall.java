package room;

public final class LeftWall {

    public static final float WIDTH = 0.05f;
    public static final float HEIGHT = 3.0f;
    public static final float DEPTH = 10.0f;

    private static final float X = WIDTH / 2.0f;
    private static final float Y = HEIGHT / 2.0f;
    private static final float Z = DEPTH / 2.0f;

    // position on the left of the flooring
    private static final float CENTRE_X = -5.0f;
    private static final float CENTRE_Y = 1.5f;
    private static final float CENTRE_Z = 0.0f;

    public static final float[] VERTICES = {
        // front (+Z)
        -X, -Y,  Z,   0, 0, 1,   0, 0,
        X, -Y,  Z,   0, 0, 1,   1, 0,
        X,  Y,  Z,   0, 0, 1,   1, 1,
        -X,  Y,  Z,   0, 0, 1,   0, 1,
        // back (-Z)
        X, -Y, -Z,   0, 0, -1,  0, 0,
        -X, -Y, -Z,   0, 0, -1,  1, 0,
        -X,  Y, -Z,   0, 0, -1,  1, 1,
        X,  Y, -Z,   0, 0, -1,  0, 1,
        // right (+X)
        X, -Y,  Z,   1, 0, 0,   0, 0,
        X, -Y, -Z,   1, 0, 0,   1, 0,
        X,  Y, -Z,   1, 0, 0,   1, 1,
        X,  Y,  Z,   1, 0, 0,   0, 1,
        // left (-X)
        -X, -Y, -Z,  -1, 0, 0,   0, 0,
        -X, -Y,  Z,  -1, 0, 0,   1, 0,
        -X,  Y,  Z,  -1, 0, 0,   1, 1,
        -X,  Y, -Z,  -1, 0, 0,   0, 1,
        // top (+Y)
        -X,  Y,  Z,   0, 1, 0,   0, 0,
        X,  Y,  Z,   0, 1, 0,   1, 0,
        X,  Y, -Z,   0, 1, 0,   1, 1,
        -X,  Y, -Z,   0, 1, 0,   0, 1,
        // bottom (-Y)
        -X, -Y, -Z,   0, -1, 0,  0, 0,
        X, -Y, -Z,   0, -1, 0,  1, 0,
        X, -Y,  Z,   0, -1, 0,  1, 1,
        -X, -Y,  Z,   0, -1, 0,  0, 1
    };

    public static final int[] INDICES = {
        0,  1,  2,   0,  2,  3,
        4,  5,  6,   4,  6,  7,
        8,  9, 10,   8, 10, 11,
        12, 13, 14,  12, 14, 15,
        16, 17, 18,  16, 18, 19,
        20, 21, 22,  20, 22, 23
    };

    private LeftWall() {
        // private constructor to prevent instantiation
    }
}