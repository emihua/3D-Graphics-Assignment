package objects; 

/**
 * This class stores the vertex and index data for a cube centred at the origin with a side length of 1.0.
 * 
 * Source: vertex and index data taken directly from the lab materials provided by Dr Steve Maddock. 
 * This data is not my own work.
 * 
 * Modifications by Emily (05/11/2025):
 * - Added comments for clarity of the vertex and index data for better visualisaiton. 
 * - No changes made to the actual vertex and index data.
 * 
 * @author Emily (comments only)
 * @version 1.0
 */

public final class Cube {
    
    // Anticlockwise order of vertices for each face of the cube
    // x,y,z nx,ny,nz s,t   
    public static final float[] vertices = new float[] {
        // Left face (-x), vertices 0-3
        -0.5f, -0.5f, -0.5f,    -1, 0, 0,   0.0f, 0.0f, 
        -0.5f, -0.5f, 0.5f,     -1, 0, 0,   1.0f, 0.0f,
        -0.5f, 0.5f, -0.5f,     -1, 0, 0,   0.0f, 1.0f,
        -0.5f, 0.5f, 0.5f,      -1, 0, 0,   1.0f, 1.0f,

        // Right face (+x), vertices 4-7
        0.5f, -0.5f, -0.5f,     1, 0, 0,    1.0f, 0.0f,
        0.5f, -0.5f, 0.5f,      1, 0, 0,    0.0f, 0.0f,
        0.5f, 0.5f, -0.5f,      1, 0, 0,    1.0f, 1.0f,
        0.5f, 0.5f, 0.5f,       1, 0, 0,    0.0f, 1.0f,

        // Front/back faces (-z/+z), vertices 8-15
        -0.5f, -0.5f, -0.5f,    0, 0, -1,   1.0f, 0.0f,
        -0.5f, -0.5f, 0.5f,     0, 0, 1,    0.0f, 0.0f,
        -0.5f, 0.5f, -0.5f,     0, 0, -1,   1.0f, 1.0f,
        -0.5f, 0.5f, 0.5f,      0, 0, 1,    0.0f, 1.0f,
        0.5f, -0.5f, -0.5f,     0, 0,-1,    0.0f, 0.0f,
        0.5f, -0.5f, 0.5f,      0, 0, 1,    1.0f, 0.0f,
        0.5f, 0.5f, -0.5f,      0, 0, -1,   0.0f, 1.0f,
        0.5f, 0.5f, 0.5f,       0, 0, 1,    1.0f, 1.0f,

        // Top/bottom faces (+y/-y), vertices 16-23
        -0.5f, -0.5f, -0.5f,    0, -1, 0,   0.0f, 0.0f,
        -0.5f, -0.5f, 0.5f,     0, -1, 0,   0.0f, 1.0f,
        -0.5f, 0.5f, -0.5f,     0, 1, 0,    0.0f, 1.0f,
        -0.5f, 0.5f, 0.5f,      0, 1, 0,    0.0f, 0.0f,
        0.5f, -0.5f, -0.5f,     0, -1, 0,   1.0f, 0.0f,
        0.5f, -0.5f, 0.5f,      0, -1, 0,   1.0f, 1.0f,
        0.5f, 0.5f, -0.5f,      0, 1, 0,    1.0f, 1.0f,
        0.5f, 0.5f, 0.5f,       0, 1, 0,    1.0f, 0.0f
    };

    public static final int[] indices = new int[] {
        // Left face (-x)
        0,1,3, // bottom left triangle
        3,2,0, // top right triangle

        // Right face (+x)
        4,6,7, 
        7,5,4, 

        // Front face (+z)
        9,13,15, 
        15,11,9, 

        // Back face (-z)
        8,10,14, 
        14,12,8, 

        // Bottom face (-y)
        16,20,21,
        21,17,16,

        // Top face (+y)
        23,22,18, 
        18,19,23

    };
}