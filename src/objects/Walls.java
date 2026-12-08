package objects;

import com.jogamp.opengl.GL3;
import java.util.ArrayList;
import gmaths.Mat4;
import gmaths.Mat4Transform;
import input.Camera;
import model.*;

/**
 * Museum room walls made of scaled cubes. 
 * - Cream walls in area 1
 * - Stone textured wall in area 2
 * - Dark brown walls in area 3
 * - Ceiling panels with 2x ambient
 * 
 * @author Emily Huang
 */

public final class Walls extends SceneObject {

    private static final float ROOM_WIDTH = 75f;
    private static final float ROOM_DEPTH = 30f;
    private static final float WALL_HEIGHT = 25f;
    private static final float THICKNESS = 0.3f;

    private static final float WINDOW_WIDTH = 18f; 
    private static final float WINDOW_HEIGHT = 20f;
    private static final float WINDOW_BOTTOM = 3f;

    float sideW = (ROOM_WIDTH - WINDOW_WIDTH) / 2f;              
    float sideX = WINDOW_WIDTH / 2f + sideW / 2f;                  
    float topH  = WALL_HEIGHT - WINDOW_BOTTOM - WINDOW_HEIGHT;      
    float topY  = WINDOW_BOTTOM + WINDOW_HEIGHT + topH / 2f;        
    float backZ = -ROOM_DEPTH / 2;

    private ArrayList<Model> walls = new ArrayList<>();

    public Walls(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures);

        Shader wallShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Shader texturedWallShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_standard_d.txt");

        walls.add(makeCube( // area 1, left wall, cream colour
            gl, "leftWall", 
            Mat4.multiply(
                Mat4Transform.translate(-ROOM_WIDTH / 2f, WALL_HEIGHT / 2f, 0),
                Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH)
            ), 
            wallShader, MaterialConstants.creamWall
        ));

        walls.add(makeCube( // area 1, back wall, cream colour
            gl, "backLeft",
            Mat4.multiply(
                Mat4Transform.translate(-sideX, WALL_HEIGHT / 2f, backZ),
                Mat4Transform.scale(sideW, WALL_HEIGHT, THICKNESS)
            ),
            wallShader, MaterialConstants.creamWall
        ));

        walls.add(makeCube( // area 3, right wall, brown colour
            gl, "rightWall", 
            Mat4.multiply(
                Mat4Transform.translate(ROOM_WIDTH / 2f, WALL_HEIGHT / 2f, 0),
                Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH)
            ), 
            wallShader, MaterialConstants.darkBrownWall
        ));

        walls.add(makeCube( // area 3, back wall, brown colour
            gl, "backRight", 
            Mat4.multiply(
                Mat4Transform.translate(sideX, WALL_HEIGHT / 2f, backZ),
                Mat4Transform.scale(sideW, WALL_HEIGHT, THICKNESS)
            ), 
            wallShader, MaterialConstants.darkBrownWall
        ));

        walls.add(makeCube( // area 2, stone wall above window
            gl, "backTop", 
            Mat4.multiply(
                Mat4Transform.translate(0, topY, backZ),
                Mat4Transform.scale(WINDOW_WIDTH, topH, THICKNESS)
            ), 
            texturedWallShader, MaterialConstants.plainDull, "wall1"
        ));

        walls.add(makeCube( // area 2, stone wall below window
            gl, "backBottom", 
            Mat4.multiply(
                Mat4Transform.translate(0, WINDOW_BOTTOM / 2f, backZ),
                Mat4Transform.scale(WINDOW_WIDTH, WINDOW_BOTTOM, THICKNESS)
            ), 
            texturedWallShader, MaterialConstants.plainDull, "wall1"
        ));

        // ceiling panels
        float areaW = 25f;
        float ceilingY = WALL_HEIGHT + THICKNESS / 2f;

        walls.add(makeCube( // area 1 ceiling, cream
            gl, "ceilingLeft",
            Mat4.multiply(
                Mat4Transform.translate(-areaW, ceilingY, 0),
                Mat4Transform.scale(areaW, THICKNESS, ROOM_DEPTH)
            ),
            wallShader, MaterialConstants.creamCeiling
        ));

        walls.add(makeCube( // area 2 ceiling, light brown
            gl, "ceilingMiddle",
            Mat4.multiply(
                Mat4Transform.translate(0, ceilingY, 0),
                Mat4Transform.scale(areaW, THICKNESS, ROOM_DEPTH)
            ),
            wallShader, MaterialConstants.lightBrownCeiling
        ));

        walls.add(makeCube( // area 3 ceiling, dark brown
            gl, "ceilingRight",
            Mat4.multiply(
                Mat4Transform.translate(areaW, ceilingY, 0),
                Mat4Transform.scale(areaW, THICKNESS, ROOM_DEPTH)
            ),
            wallShader, MaterialConstants.darkBrownCeiling
        ));
    }

    public void render(GL3 gl) { for (Model w: walls) w.render(gl); }
}
