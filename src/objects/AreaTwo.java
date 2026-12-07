package objects;

import model.*; 
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import java.util.ArrayList;

/**
 * 
 * Area 2: 
 * Made entirely of rectangular planes representing: 
 * 1. A window frame 
 * 2. Hanging vines separating this area from the other two areas
 * 3. Pillars next to the window
 * 4. Grass in random locations on the floor
 * 
 * @author Emily Huang
 */

public final class AreaTwo extends SceneObject {
    private ArrayList<Model> parts = new ArrayList<>();

    private static final float ROOM_DEPTH       = 30f;
    private static final float WALL_HEIGHT      = 25f;
    private static final float AREA_WIDTH       = 25f;
    private static final float WINDOW_BOTTOM    = 3f;
    private static final float WINDOW_HEIGHT    = 20f;
    private static final float WINDOW_WIDTH     = 18f;
    private static final float BOUNDARY_X       = AREA_WIDTH / 2f;
    private static final float THICKNESS        = 0.3f;
    private static final float BACK_FACE_Z      = -ROOM_DEPTH / 2f + THICKNESS / 2f; 
    private static final float PILLAR_DEPTH     = 3f; 

    public AreaTwo(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures); 
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_plane.txt");

        Mat4 faceSideways = Mat4.multiply(Mat4Transform.rotateAroundY(90), Mat4Transform.rotateAroundX(90));
        parts.add(makePlane( // vines on left side of area 2
            gl, "vineLeft",
            Mat4.multiply(
                Mat4Transform.translate(-BOUNDARY_X, WALL_HEIGHT / 2f, 0f),
                Mat4.multiply(faceSideways, Mat4Transform.scale(31.45f, 1f, WALL_HEIGHT))
            ),
            shader, MaterialConstants.plainDull, "vine1"
        ));
        Mat4 faceSidewaysFlipped = Mat4.multiply(Mat4Transform.rotateAroundY(-90), Mat4Transform.rotateAroundX(90));
        parts.add(makePlane(
            gl, "vineRight",
            Mat4.multiply( // vines on right side of area 2
                Mat4Transform.translate(BOUNDARY_X, WALL_HEIGHT / 2f, 0f),
                Mat4.multiply(faceSidewaysFlipped, Mat4Transform.scale(-31.45f, 1f, WALL_HEIGHT))
            ),
            shader, MaterialConstants.plainDull, "vine1"
        ));
        parts.add(makePlane(
            gl, "vineWindow",
             Mat4.multiply(
                Mat4Transform.translate(0f, WALL_HEIGHT / 2f, BACK_FACE_Z + PILLAR_DEPTH + 0.05f),
                Mat4.multiply(
                    Mat4Transform.rotateAroundX(90), 
                    Mat4Transform.scale(2f * BOUNDARY_X, 1f, WALL_HEIGHT)
                )
            ),
            shader, MaterialConstants.plainDull, "vine2"
        ));
        
        // pillars next to the window
        float winEdge = WINDOW_WIDTH / 2f;
        float dx = BOUNDARY_X - winEdge;             
        float panelWidth = (float) Math.sqrt(dx * dx + PILLAR_DEPTH * PILLAR_DEPTH);
        float angle = (float) Math.toDegrees(Math.atan2(PILLAR_DEPTH, dx));
        float centreX = (BOUNDARY_X + winEdge) / 2f;
        float centreY = WALL_HEIGHT / 2f;
        float centreZ = BACK_FACE_Z + PILLAR_DEPTH / 2f;
    
        Mat4 leftRot  = Mat4.multiply(Mat4Transform.rotateAroundY( angle), Mat4Transform.rotateAroundX(90));
        Mat4 rightRot = Mat4.multiply(Mat4Transform.rotateAroundY(-angle), Mat4Transform.rotateAroundX(90));
        
        parts.add(makePlane( // pillar on left side of window
            gl, "pillarLeft",
            Mat4.multiply(
                Mat4Transform.translate(-centreX, centreY, centreZ),
                Mat4.multiply(leftRot, Mat4Transform.scale(panelWidth, 1f, WALL_HEIGHT))),
            shader, MaterialConstants.plainDull, "pillar1"
        ));
        parts.add(makePlane( // pillar on right side of window
            gl, "pillarRight",
            Mat4.multiply(
                Mat4Transform.translate(centreX, centreY, centreZ),
                Mat4.multiply(rightRot, Mat4Transform.scale(panelWidth, 1f, WALL_HEIGHT))),
            shader, MaterialConstants.plainDull, "pillar2"
        ));
        
        parts.add(makePlane( // window frame
            gl, "windowFrame",
            Mat4.multiply(
                Mat4Transform.translate(0f, WINDOW_BOTTOM + WINDOW_HEIGHT / 2f, BACK_FACE_Z),
                Mat4.multiply(Mat4Transform.rotateAroundX(90), Mat4Transform.scale(WINDOW_WIDTH, 1f, WINDOW_HEIGHT))),
            shader, MaterialConstants.plainDull, "window"
        ));

        // grass scattered across floor 
        String[] grassTex = {"grass1", "grass2", "grass3"};
        Shader grassShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_grass.txt");

        for (int i = 0; i < 40; i++) {
            float x = (float) (Math.random() * 20 - 10);
            float z = (float) (Math.random() * 24 - 12);
            float w = 5f + (float) (Math.random() * 3);    // width 3 - 6
            float h = 6f + (float) (Math.random() * 4);    // height 5 - 9
            float turn = (float) (Math.random() * 180);
            String tex = grassTex[(int) (Math.random() * 3)];

            for (int k = 0; k < 2; k++) {
                parts.add(makePlane(gl, "grass",
                    Mat4.multiply(
                        Mat4Transform.translate(x, h / 2f, z),
                        Mat4.multiply(Mat4Transform.rotateAroundY(turn + 90 * k),
                            Mat4.multiply(Mat4Transform.rotateAroundX(90), Mat4Transform.scale(w, 1f, h)))),
                    grassShader, MaterialConstants.plainDull, tex));
            }
        }
    }

    public void render(GL3 gl) {
        for (Model p : parts) p.render(gl);
    }
}
