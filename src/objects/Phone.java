package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;

/**
 * Represents a phone on a stand in the scene comprised of 6 cubes and one plane:
 * 5 cubes for the body, 1 cube for the stand, and 1 plane for the screen glowing effect. 
 * 
 * @author Emily Huang 
 * @version 1.0 (06/11/2026)
 */

public final class Phone {

    private Light light;
    private Camera camera;
    private Model backBody, topBody, leftBody, rightBody, bottomBody, stand, screen;
    
    // Phone dimensions
    private static final float PHONE_WIDTH = 6.0f;
    private static final float PHONE_HEIGHT = 10.0f; 
    private static final float BACK_DEPTH = 0.5f;
    private static final float FRAME_DEPTH = 0.2f;

    // Screen dimensions
    private static final float SCREEN_WIDTH = 5.0f;
    private static final float SCREEN_HEIGHT = 5.5f;

    // Frame around screen dimensions
    private static final float SIDE = (PHONE_WIDTH - SCREEN_WIDTH) / 2;
    private static final float TOP = 0.8f;
    private static final float BOTTOM = PHONE_HEIGHT - SCREEN_HEIGHT - TOP; 

    // Phone stand dimensions
    private static final float STAND_WIDTH = 3.0f; 
    private static final float STAND_DEPTH = 0.2f;
    private static final float STAND_HEIGHT = 0.6f; 

    public Phone(GL3 gl, Light light, Camera camera, TextureLibrary textures, Mat4 modelMatrix) {
        
        this.light = light;
        this.camera = camera; 
        Vec3 plastic = new Vec3(0.15f, 0.15f, 0.2f); // temp body & stand colour, will texture map this too later

        float frameZ = BACK_DEPTH + (FRAME_DEPTH / 2); // z centre of frame pieces
        float gapY = (PHONE_HEIGHT / 2) - TOP - (SCREEN_HEIGHT / 2);  // y centre of screen 

        backBody = makePhone(
            gl, "phoneBack", plastic,
            place(modelMatrix, 0, 0, BACK_DEPTH / 2, PHONE_WIDTH, PHONE_HEIGHT, BACK_DEPTH));
        topBody = makePhone(
            gl, "phoneTop", plastic,
            place(modelMatrix, 0, PHONE_HEIGHT / 2 - TOP / 2, frameZ, PHONE_WIDTH, TOP, FRAME_DEPTH));
        bottomBody = makePhone(
            gl, "phoneBottom", plastic,
            place(modelMatrix, 0, -PHONE_HEIGHT / 2 + BOTTOM / 2, frameZ, PHONE_WIDTH, BOTTOM, FRAME_DEPTH));
        leftBody = makePhone(
            gl, "phoneLeft", plastic,
            place(modelMatrix, -PHONE_WIDTH / 2 + SIDE / 2, gapY, frameZ, SIDE, SCREEN_HEIGHT, FRAME_DEPTH));
        rightBody = makePhone(
            gl, "phoneRight",  plastic,
            place(modelMatrix,  PHONE_WIDTH / 2 - SIDE / 2, gapY, frameZ, SIDE, SCREEN_HEIGHT, FRAME_DEPTH));
        
        Mat4 screenMatrix = Mat4.multiply(modelMatrix,
            Mat4.multiply(Mat4Transform.translate(0, gapY, BACK_DEPTH + 0.01f),
            Mat4.multiply(Mat4Transform.rotateAroundX(90),
                Mat4Transform.scale(SCREEN_WIDTH, 1f, SCREEN_HEIGHT))));
        screen = makeScreen(gl, "phoneScreen", textures, screenMatrix);
        
        stand = makePhone(
            gl, "phoneStand", plastic,
            place(modelMatrix, 0, (-PHONE_HEIGHT / 2) - (STAND_HEIGHT / 2), BACK_DEPTH / 2, STAND_WIDTH, STAND_HEIGHT, STAND_DEPTH));
    }

    // Helper method to translate the phone
    private Mat4 place(Mat4 parent, float tx, float ty, float tz, float sx, float sy, float sz) {
        return Mat4.multiply(parent,
            Mat4.multiply(Mat4Transform.translate(tx, ty, tz), Mat4Transform.scale(sx, sy, sz)));
    }

    private Model makePhone(
        GL3 gl, String name, Vec3 colour, Mat4 m) {

        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Material material = new Material(colour, colour, new Vec3(0.2f, 0.2f, 0.2f), 32f);

        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    private Model makeScreen(
        GL3 gl, String name, TextureLibrary textures, Mat4 m) {

        Mesh mesh = new Mesh(gl, Plane.vertices, Plane.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_screen.txt");
        Material material = new Material(new Vec3(1, 1, 1), new Vec3(1, 1, 1), new Vec3(0.3f, 0.3f, 0.3f), 32f);
        
        material.setDiffuseMap(textures.get("screen"));
        material.setEmissionMap(textures.get("screen"));

        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    public void render(GL3 gl) {
        backBody.render(gl);
        topBody.render(gl);
        leftBody.render(gl);
        rightBody.render(gl);
        bottomBody.render(gl);
        stand.render(gl);
        screen.render(gl);
    }
}
