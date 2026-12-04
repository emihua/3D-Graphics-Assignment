package objects;

import com.jogamp.opengl.GL3;

import gmaths.Mat4;
import gmaths.Mat4Transform;
import input.Camera;
import model.*;

/**
 * 
 * These are the walls of the museum room, excluding the ceiling and back wall so user can see the scene. 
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

    private Model leftWall, rightWall, backTop, backBottom, backLeft, backRight;

    public Walls(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures);

        Shader wallShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Shader texturedWallShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_standard_d.txt");

        // cream coloured wall for area 1
        leftWall = makePlainCube(
            gl, "leftWall",
            Mat4.multiply(
                Mat4Transform.translate(-ROOM_WIDTH / 2f, WALL_HEIGHT / 2f, 0),
                Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH)
            ),
            MaterialConstants.creamWall, wallShader
        );

        // cream coloured wall for area 1
        backLeft = makePlainCube(
            gl, "backLeft",
            Mat4.multiply(
                Mat4Transform.translate(-sideX, WALL_HEIGHT / 2f, backZ),
                Mat4Transform.scale(sideW, WALL_HEIGHT, THICKNESS)
            ),
            MaterialConstants.creamWall, wallShader
        );

        // dark brown wall for area 3
        rightWall = makePlainCube(
            gl, "rightWall",
            Mat4.multiply(
                Mat4Transform.translate(ROOM_WIDTH / 2f, WALL_HEIGHT / 2f, 0),
                Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH)
            ),
            MaterialConstants.darkBrownWall, wallShader
        );

        // dark brown wall for area 3
        backRight = makePlainCube(
            gl, "backRight",
            Mat4.multiply(
                Mat4Transform.translate(sideX, WALL_HEIGHT / 2f, backZ),
                Mat4Transform.scale(sideW, WALL_HEIGHT, THICKNESS)
            ),
            MaterialConstants.darkBrownWall, wallShader
        );

        // textured stone wall above the window for area 2
        backTop = makeTexturedCube(
            gl, "backTop",
            Mat4.multiply(
                Mat4Transform.translate(0, topY, backZ),
                Mat4Transform.scale(WINDOW_WIDTH, topH, THICKNESS)
            ),
            texturedWallShader, "wall1"
        );

        // textured stone wall below the window for area 2 
        backBottom = makeTexturedCube(
            gl, "backBottom",
            Mat4.multiply(
                Mat4Transform.translate(0, WINDOW_BOTTOM / 2f, backZ),
                Mat4Transform.scale(WINDOW_WIDTH, WINDOW_BOTTOM, THICKNESS)
            ),
            texturedWallShader, "wall1"
        );
    }

    public void render(GL3 gl) {
        leftWall.render(gl);
        rightWall.render(gl);
        backRight.render(gl);
        backTop.render(gl);
        backBottom.render(gl);
        backLeft.render(gl);
    }
}
