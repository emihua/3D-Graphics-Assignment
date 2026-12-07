package objects;

import model.*;
import input.*;
import gmaths.*;
import java.util.ArrayList;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * Represents a phone on a stand in the scene comprised of 6 cubes and one plane:
 * 5 cubes for the body, 1 cube for the stand, and 1 plane for the screen glowing effect. 
 * 
 * @author Emily Huang
 */

public final class Phone extends SceneObject{

    private Model screen;
    private ArrayList<Model> parts = new ArrayList<>();
    
    private boolean showingMessage = false;
    private Material messageScreen, homeScreen;

    // Phone dimensions
    private static final float PHONE_WIDTH =    6.0f;
    private static final float PHONE_HEIGHT =   10.0f; 
    private static final float BACK_DEPTH =     0.5f;
    private static final float FRAME_DEPTH =    0.2f;

    // Screen dimensions
    private static final float SCREEN_WIDTH =   5.0f;
    private static final float SCREEN_HEIGHT =  6.0f;

    // Frame around screen dimensions
    private static final float SIDE =   (PHONE_WIDTH - SCREEN_WIDTH) / 2;
    private static final float TOP =    0.8f;
    private static final float BOTTOM = PHONE_HEIGHT - SCREEN_HEIGHT - TOP; 

    // Phone stand dimensions
    private static final float STAND_WIDTH =    3.0f; 
    private static final float STAND_DEPTH =    0.2f;
    private static final float STAND_HEIGHT =   0.6f;
    
    // Phone face directions for frag shader
    private static final Vec3 NONE =    new Vec3( 0,  0,  0);
    private static final Vec3 FRONT =   new Vec3( 0,  0,  1);
    private static final Vec3 BACK =    new Vec3( 0,  0, -1);
    private static final Vec3 LEFT =    new Vec3(-1,  0,  0);
    private static final Vec3 RIGHT =   new Vec3( 1,  0,  0);
    private static final Vec3 UP =      new Vec3( 0,  1,  0);
    private static final Vec3 DOWN =    new Vec3( 0, -1,  0);

    public Phone(GL3 gl, Light light, Camera camera, TextureLibrary textures, Mat4 modelMatrix) {
        super(light, camera, textures);

        float frameZ = BACK_DEPTH + (FRAME_DEPTH / 2); // z centre of frame pieces
        float gapY = (PHONE_HEIGHT / 2) - TOP - (SCREEN_HEIGHT / 2);  // y centre of screen 

        parts.add(makeCube(
            gl, "phoneBack",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, 0, BACK_DEPTH / 2),
                Mat4Transform.scale(PHONE_WIDTH, PHONE_HEIGHT, BACK_DEPTH)
            )),
            phoneShader(gl, BACK, NONE, 0f, 0f, 1f, 1f),
            MaterialConstants.phonePlastic
        )); 
        parts.add(makeCube(
            gl, "phoneTop",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, PHONE_HEIGHT / 2 - TOP / 2, frameZ),
                Mat4Transform.scale(PHONE_WIDTH, TOP, FRAME_DEPTH)
            )),
            phoneShader(gl, FRONT, DOWN, 0.0f, 0.92f, 1.0f, 1.0f),
            MaterialConstants.phonePlastic, "phone_front"
        ));
        parts.add(makeCube(
            gl, "phoneBottom",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, -PHONE_HEIGHT / 2 + BOTTOM / 2, frameZ),
                Mat4Transform.scale(PHONE_WIDTH, BOTTOM, FRAME_DEPTH)
            )),
            phoneShader(gl, FRONT, UP, 0.0f, 0.0f, 1.0f, 0.32f),
            MaterialConstants.phonePlastic, "phone_front"
        ));
        parts.add(makeCube(
            gl, "phoneLeft",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(-PHONE_WIDTH / 2 + SIDE / 2, gapY, frameZ),
                Mat4Transform.scale(SIDE, SCREEN_HEIGHT, FRAME_DEPTH)
            )),
            phoneShader(gl, FRONT, RIGHT, 0.0f, 0.32f, 0.07f, 0.93f),
            MaterialConstants.phonePlastic, "phone_front"
        ));
        parts.add(makeCube(
            gl, "phoneRight",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(PHONE_WIDTH / 2 - SIDE / 2, gapY, frameZ),
                Mat4Transform.scale(SIDE, SCREEN_HEIGHT, FRAME_DEPTH)
            )),
            phoneShader(gl, FRONT, LEFT, 0.93f, 0.32f, 0.985f, 0.93f),
            MaterialConstants.phonePlastic, "phone_front"
        ));

        // stand
        parts.add(makeCube(
            gl, "phoneStand",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, (-PHONE_HEIGHT / 2) - (STAND_HEIGHT / 2), BACK_DEPTH / 2),
                Mat4Transform.scale(STAND_WIDTH, STAND_HEIGHT, STAND_DEPTH))),
            phoneShader(gl, NONE, NONE, 0f, 0f, 1f, 1f),
            MaterialConstants.phoneStand
        ));

        Shader screenShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_screen.txt");
        screen = makePlane(
            gl, "phoneScreen",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, gapY, BACK_DEPTH + 0.05f),
                Mat4.multiply(
                    Mat4Transform.rotateAroundX(90),
                    Mat4Transform.scale(SCREEN_WIDTH, 1f, SCREEN_HEIGHT))
                )),
            screenShader, MaterialConstants.phoneScreen, "screen"
        );
        screen.getMaterial().setEmissionMap(textures.get("screen"));
        parts.add(screen);

        homeScreen = screen.getMaterial();
        messageScreen = MaterialConstants.phoneScreen.clone();
        messageScreen.setDiffuseMap(textures.get("temp"));
        messageScreen.setEmissionMap(textures.get("temp"));
    }

    private Shader phoneShader(GL3 gl, Vec3 texFace, Vec3 innerFace, float uMin, float vMin, float uMax, float vMax) {
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_phone.txt");
        shader.use(gl);
        shader.setVec3(gl, "texFace", texFace);
        shader.setVec3(gl, "innerFace", innerFace);
        shader.setVec3(gl, "uvMin", new Vec3(uMin, vMin, 0));
        shader.setVec3(gl, "uvMax", new Vec3(uMax, vMax, 0));
        return shader;
    }

    public void setRobotNear(boolean near) {
        if (near != showingMessage) {
            showingMessage = near;
            screen.setMaterial(near ? messageScreen : homeScreen);
        }
    }

    public void render(GL3 gl) {
        for (Model p : parts) {
            p.render(gl);
        }
    }
}
