package objects;

import model.*;
import input.*;
import gmaths.*;
import java.util.ArrayList;
import com.jogamp.opengl.*;

/**
 * Represents a phone on a stand in the scene comprised of 6 cubes and one plane:
 * 5 cubes for the body, 1 cube for the stand, and 1 plane for the screen glowing effect. 
 * 
 * @author Emily Huang
 */

public final class Phone extends SceneObject{

    private ArrayList<Model> parts = new ArrayList<>();
    
    private boolean showingMessage = false;
    private Material messageScreen, homeScreen;

    // Phone dimensions
    private static final float PHONE_WIDTH = 6.0f;
    private static final float PHONE_HEIGHT = 10.0f; 
    private static final float BACK_DEPTH = 0.5f;
    private static final float FRAME_DEPTH = 0.1f;
    private static final float BORDER = 0.2f;

    private static final float INNER_WIDTH  = PHONE_WIDTH - 2 * BORDER;
    private static final float INNER_HEIGHT = PHONE_HEIGHT - 2 * BORDER;

    private static final float STAND_WIDTH  = 3.0f;
    private static final float STAND_HEIGHT = 0.6f;
    private static final float STAND_DEPTH  = 0.2f;

    Model front;

    public Phone(GL3 gl, Light light, Camera camera, TextureLibrary textures, Mat4 modelMatrix) {
        super(light, camera, textures);

        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Shader frontShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_standard_dse.txt");

        float frameZ = BACK_DEPTH + FRAME_DEPTH / 2;
        float topY   =  PHONE_HEIGHT / 2 - BORDER / 2;
        float sideX  =  PHONE_WIDTH / 2 - BORDER / 2;

        // phone parts
        parts.add(makeCube( 
            gl, "phoneBack",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, 0, BACK_DEPTH / 2),
                Mat4Transform.scale(PHONE_WIDTH, PHONE_HEIGHT, BACK_DEPTH)
            )),
            shader, MaterialConstants.phonePlastic)); 
        parts.add(makeCube(gl, "phoneTop",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, topY, frameZ),
                Mat4Transform.scale(PHONE_WIDTH, BORDER, FRAME_DEPTH))),
            shader, MaterialConstants.phonePlastic));
        parts.add(makeCube(gl, "phoneBottom",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, -topY, frameZ),
                Mat4Transform.scale(PHONE_WIDTH, BORDER, FRAME_DEPTH))),
            shader, MaterialConstants.phonePlastic));
        parts.add(makeCube(gl, "phoneLeft",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(-sideX, 0, frameZ),
                Mat4Transform.scale(BORDER, INNER_HEIGHT, FRAME_DEPTH))),
            shader, MaterialConstants.phonePlastic));
        parts.add(makeCube(gl, "phoneRight",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(sideX, 0, frameZ),
                Mat4Transform.scale(BORDER, INNER_HEIGHT, FRAME_DEPTH))),
            shader, MaterialConstants.phonePlastic));
        
        // phone stand
        parts.add(makeCube(gl, "phoneStand",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, -PHONE_HEIGHT / 2 - STAND_HEIGHT / 2, BACK_DEPTH / 2),
                Mat4Transform.scale(STAND_WIDTH, STAND_HEIGHT, STAND_DEPTH))),
            shader, MaterialConstants.phoneStand));
        
        // phone screen and buttons
        front = makePlane(gl, "phoneFront",
            Mat4.multiply(modelMatrix, Mat4.multiply(
                Mat4Transform.translate(0, 0, BACK_DEPTH + 0.01f),
                Mat4.multiply(Mat4Transform.rotateAroundX(90),
                    Mat4Transform.scale(INNER_WIDTH, 1f, INNER_HEIGHT)))),
            frontShader, MaterialConstants.phoneScreen, "phone", "phone_specular", "phone_emission");
        parts.add(front);
        
        // for change when robot is near
        homeScreen = front.getMaterial();
        messageScreen = MaterialConstants.phoneScreen.clone();
        messageScreen.setEmissionMap(textures.get("temp"));

        System.out.println("emission map: " + front.getMaterial().getEmissionMap());
    }

    public void setRobotNear(boolean near) {
        if (near != showingMessage) {
            showingMessage = near;
            front.getMaterial().setEmissionMap(textures.get(near ? "phone_emission" : "phone_message_emission"));
        }
    }

    public void render(GL3 gl) {
        for (Model p : parts) {
            p.render(gl);
        }
    }
}
