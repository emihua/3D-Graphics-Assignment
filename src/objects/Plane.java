package objects;

/**
 * Flat 1x1 plane made of 2 triangles centred on the origin. 
 * 
 * @author Emily Huang
 * @version 1.0 (06/11/2026)
 */

public final class Plane {
    
    public static final float[] vertices = {
        -0.5f, 0.0f, -0.5f,     0.0f, 1.0f, 0.0f,   0.0f, 1.0f,
        -0.5f, 0.0f, 0.5f,      0.0f, 1.0f, 0.0f,   0.0f, 0.0f, 
        0.5f, 0.0f, 0.5f,       0.0f, 1.0f, 0.0f,   1.0f, 0.0f,  
        0.5f, 0.0f, -0.5f,      0.0f, 1.0f, 0.0f,   1.0f, 1.0f    
    };
 
    // Two triangles
    public static final int[] indices = {
        0, 1, 2,
        0, 2, 3
    };
}
