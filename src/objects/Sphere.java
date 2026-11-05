package objects;

/**
 * This class stores the vertex and index data for a sphere centred at the origin with a radius of 0.5.
 * 
 * Source: vertex and index data taken directly from the lab materials provided by Dr Steve Maddock. 
 * This data is not my own work.
 * 
 * Modifications by Emily (05/11/2025):
 * - Added comments to explain the vertex and index data for better visualization. 
 * - No changes made to the actual vertex and index data.
 * 
 * @author Emily (comments only)
 * @version 1.0
 */

public final class Sphere {

    // Number of longitudinal and latitudinal points around the sphere (resolution of the sphere)
    private static final int  XLONG = 30;
    private static final int YLAT = 30;

    public static final float vertices[] = createVertices();
    public static final int indices[] = createIndices();

    // x,y,z nx,ny,nz s,t
    private static float[] createVertices() {
        double r = 0.5; 
        int step = 8; // number of floats per vertex

        float[] vertices = new float[XLONG * YLAT * step];

        // loop from bottom to top of sphere
        for (int j=0; j<YLAT; ++j) {
            double b = Math.toRadians(-90+180*(double)(j)/(YLAT-1));
            // loop around the sphere
            for (int i=0; i<XLONG; ++i) {
                double a = Math.toRadians(360*(double)(i)/(XLONG-1));
                double z = Math.cos(b) * Math.cos(a);
                double x = Math.cos(b) * Math.sin(a);
                double y = Math.sin(b);
                int base = j*XLONG*step;
                vertices[base + i*step+0] = (float)(r*x);
                vertices[base + i*step+1] = (float)(r*y);
                vertices[base + i*step+2] = (float)(r*z); 
                vertices[base + i*step+3] = (float)x;
                vertices[base + i*step+4] = (float)y;
                vertices[base + i*step+5] = (float)z;
                vertices[base + i*step+6] = (float)(i)/(float)(XLONG-1);
                vertices[base + i*step+7] = (float)(j)/(float)(YLAT-1);
            }
        }
        return vertices;

        //debugging code:
        //for (int i=0; i<vertices.length; i+=step) {
        //  System.out.println(vertices[i]+", "+vertices[i+1]+", "+vertices[i+2]);
        //}
    }

    private static int[] createIndices() {
        int[] indices = new int[(XLONG-1)*(YLAT-1)*6];
        for (int j = 0; j<YLAT-1; ++j) {
            for (int i = 0; i<XLONG-1; ++i) {
                int base = j*(XLONG-1)*6;
                // Triangle 1: bottom right
                indices[base + i*6+0] = j*XLONG+i;
                indices[base + i*6+1] = j*XLONG+i+1;
                indices[base + i*6+2] = (j+1)*XLONG+i+1;

                // Triangle 2: top left
                indices[base + i*6+3] = j*XLONG+i;
                indices[base + i*6+4] = (j+1)*XLONG+i+1;
                indices[base + i*6+5] = (j+1)*XLONG+i;
            }
        }
        return indices;
    
        //debugging code:
        //for (int i=0; i<indices.length; i+=3) {
        //  System.out.println(indices[i]+", "+indices[i+1]+", "+indices[i+2]);
        //}
    }
}
