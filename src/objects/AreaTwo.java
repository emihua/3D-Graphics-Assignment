package objects;

import model.*; 
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * 
 * Area 2: 
 * Contains 8 rectangular planes representing: 
 * 1. A window frame 
 * 2. Vines separating this area from the other two areas
 * 3. Pillars next to the window
 * 4. Grass on the floor
 * 
 * @author Emily Huang
 * @version 1.0 (17/11/2026)
 */

public final class AreaTwo extends SceneObject {
    private Model vine1, vine2, vine3, windowFrame, pillar1, pillar2, grass, wallLeft, wallRight, wallTop, wallBottom; 

    private static final float ROOM_WIDTH  = 75f;
    private static final float ROOM_DEPTH  = 30f;
    private static final float WALL_HEIGHT = 25f;
    private static final float AREA_WIDTH = 25f;
    private static final float WINDOW_BOTTOM = 3f;
    private static final float WINDOW_HEIGHT = 20f;
     private static final float WINDOW_WIDTH   = 18f;
    
    private static final float BACK_WALL_Z = -ROOM_DEPTH / 2f;                 // centre of the back wall's thickness
    private static final float WINDOW_TOP  = WINDOW_BOTTOM + WINDOW_HEIGHT;    // 22
    private static final float TOP_HEIGHT  = WALL_HEIGHT - WINDOW_TOP;     
    private static final float BOUNDARY_X  = AREA_WIDTH / 2f;    // 3
    private static final float SIDE_WIDTH  = BOUNDARY_X - WINDOW_WIDTH / 2f;   // 5


    private static final float THICKNESS = 0.3f;
    private static final float BACK_FACE_Z    = -ROOM_DEPTH / 2f + THICKNESS / 2f; 

    // vine curtains separating the area
    private static final float VINE_HEIGHT = WALL_HEIGHT;
    private static final float VINE_DEPTH  = ROOM_DEPTH;

    // pillars next to window
    private static final float PILLAR_HEIGHT = WALL_HEIGHT;
    private static final float PILLAR_DEPTH = 3f; 

    public AreaTwo(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures); 

        // vine curtains
        Shader vShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_window.txt");
        Material vMat = new Material(new Vec3(1,1,1), new Vec3(1,1,1), new Vec3(0.1f,0.1f,0.1f), 16f);
        vMat.setDiffuseMap(textures.get("vine1"));
        Mat4 faceSideways = Mat4.multiply(Mat4Transform.rotateAroundY(90), Mat4Transform.rotateAroundX(90));
        vine1 = makePlane(gl, "vineLeft",
            placeObject(new Mat4(1), faceSideways, -BOUNDARY_X, VINE_HEIGHT / 2f, 0f, VINE_DEPTH, 1f, VINE_HEIGHT),
            vShader, vMat);
        vine2 = makePlane(gl, "vineRight",
            placeObject(new Mat4(1), faceSideways,  BOUNDARY_X, VINE_HEIGHT / 2f, 0f, VINE_DEPTH, 1f, VINE_HEIGHT),
            vShader, vMat);
        

        // pillars next to the window
        float winEdge = WINDOW_WIDTH / 2f;            
        float dx = BOUNDARY_X - winEdge;                    
        float panelWidth = (float) Math.sqrt(dx * dx + PILLAR_DEPTH * PILLAR_DEPTH);
        float angle = (float) Math.toDegrees(Math.atan2(PILLAR_DEPTH, dx)); 
        float centreX = (BOUNDARY_X + winEdge) / 2f;          // 10: halfway between the two edges
        float centreY = PILLAR_HEIGHT / 2f;
        float centreZ = BACK_FACE_Z + PILLAR_DEPTH / 2f;
        Material p1Mat = new Material(new Vec3(1,1,1), new Vec3(1,1,1), new Vec3(0.1f,0.1f,0.1f), 16f);
        p1Mat.setDiffuseMap(textures.get("pillar1"));
        Material p2Mat = new Material(new Vec3(1,1,1), new Vec3(1,1,1), new Vec3(0.1f,0.1f,0.1f), 16f);
        p2Mat.setDiffuseMap(textures.get("pillar2"));
        Mat4 leftRot  = Mat4.multiply(Mat4Transform.rotateAroundY( angle), Mat4Transform.rotateAroundX(90));
        Mat4 rightRot = Mat4.multiply(Mat4Transform.rotateAroundY(-angle), Mat4Transform.rotateAroundX(90));
        
        pillar1 = makePlane(gl, "pillarLeft",
            placeObject(new Mat4(1), leftRot, -centreX, centreY, centreZ, panelWidth, 1f, PILLAR_HEIGHT),
            vShader, p1Mat);

        pillar2 = makePlane(gl, "pillarRight",
            placeObject(new Mat4(1), rightRot, centreX, centreY, centreZ, panelWidth, 1f, PILLAR_HEIGHT),
            vShader, p2Mat);

        // Back wall:
        Vec3 wallColour = new Vec3(0.8f, 0.8f, 0.8f);
        float sideX = WINDOW_WIDTH / 2f + SIDE_WIDTH / 2f;   // 10

        wallLeft = makePlainCube(gl, "a2WallLeft",
            placeObject(new Mat4(1), -sideX, WALL_HEIGHT / 2f, BACK_WALL_Z, SIDE_WIDTH, WALL_HEIGHT, THICKNESS),
            wallColour, vShader);
        wallRight = makePlainCube(gl, "a2WallRight",
            placeObject(new Mat4(1),  sideX, WALL_HEIGHT / 2f, BACK_WALL_Z, SIDE_WIDTH, WALL_HEIGHT, THICKNESS),
            wallColour, vShader);

        // Stone wall
        wallTop = makeTexturedCube(gl, "a2WallTop",
            placeObject(new Mat4(1), 0f, WINDOW_TOP + TOP_HEIGHT / 2f, BACK_WALL_Z, WINDOW_WIDTH, TOP_HEIGHT, THICKNESS),
            vShader, "wall1");
        wallBottom = makeTexturedCube(gl, "a2WallBottom",
            placeObject(new Mat4(1), 0f, WINDOW_BOTTOM / 2f, BACK_WALL_Z, WINDOW_WIDTH, WINDOW_BOTTOM, THICKNESS),
            vShader, "wall1");

        // Window frame
        Material frameMat = new Material(new Vec3(1,1,1), new Vec3(1,1,1), new Vec3(0.1f,0.1f,0.1f), 16f);
        frameMat.setDiffuseMap(textures.get("window"));
        windowFrame = makePlane(gl, "windowFrame", 
            placeObject(
                new Mat4(1), 
                Mat4Transform.rotateAroundX(90),
                0f, 
                WINDOW_BOTTOM + WINDOW_HEIGHT / 2f, 
                BACK_FACE_Z, WINDOW_WIDTH, 
                1f, 
                WINDOW_HEIGHT
            ),  
            vShader, frameMat);
    }

    public void render(GL3 gl) {
        vine1.render(gl);
        vine2.render(gl);
        pillar1.render(gl);
        pillar2.render(gl);
        wallLeft.render(gl);
        wallRight.render(gl);
        wallTop.render(gl);
        wallBottom.render(gl);
        windowFrame.render(gl);
    }

}
