package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * Represents a phone on a stand in the scene comprised of 6 cubes and one plane:
 * 5 cubes for the body, 1 cube for the stand, and 1 plane for the screen glowing effect. 
 * 
 * @author Emily Huang 
 * @version 1.0 (13/11/2026)
 */

public final class Phone {

    private Light light;
    private Camera camera;
    private Model backBody, topBody, leftBody, rightBody, bottomBody, stand, screen;
    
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
        
        this.light = light;
        this.camera = camera; 
        Vec3 plastic = new Vec3(0.773f, 0.780f, 0.765f); // phone colour
        Vec3 standCol = new Vec3(0.2f, 0.20f, 0.3f); // stand colour

        float frameZ = BACK_DEPTH + (FRAME_DEPTH / 2); // z centre of frame pieces
        float gapY = (PHONE_HEIGHT / 2) - TOP - (SCREEN_HEIGHT / 2);  // y centre of screen 

        Texture frontTex = textures.get("phone_front");

        backBody = makePhone(gl, "phoneBack", plastic,
            place(modelMatrix, 0, 0, BACK_DEPTH / 2, PHONE_WIDTH, PHONE_HEIGHT, BACK_DEPTH),
            null, BACK, NONE
        );
        topBody = makePhone(gl, "phoneTop", plastic,
            place(modelMatrix, 0, PHONE_HEIGHT / 2 - TOP / 2, frameZ, PHONE_WIDTH, TOP, FRAME_DEPTH),
            frontTex, FRONT, DOWN, 0.0f, 0.92f, 1.0f, 1.0f
        );
        bottomBody = makePhone(gl, "phoneBottom", plastic,
            place(modelMatrix, 0, -PHONE_HEIGHT / 2 + BOTTOM / 2, frameZ, PHONE_WIDTH, BOTTOM, FRAME_DEPTH),
            frontTex, FRONT, UP, 0.0f, 0.0f, 1.0f, 0.32f
        );
        leftBody = makePhone(gl, "phoneLeft", plastic,
            place(modelMatrix, -PHONE_WIDTH / 2 + SIDE / 2, gapY, frameZ, SIDE, SCREEN_HEIGHT, FRAME_DEPTH),
            frontTex, FRONT, RIGHT, 0.0f, 0.32f, 0.07f, 0.93f
        );
        rightBody = makePhone(gl, "phoneRight", plastic,
            place(modelMatrix, PHONE_WIDTH / 2 - SIDE / 2, gapY, frameZ, SIDE, SCREEN_HEIGHT, FRAME_DEPTH),
            frontTex, FRONT, LEFT, 0.93f, 0.32f, 0.985f, 0.93f
        );
      
        Mat4 screenMatrix = Mat4.multiply(modelMatrix,
            Mat4.multiply(Mat4Transform.translate(0, gapY, BACK_DEPTH + 0.05f),
            Mat4.multiply(Mat4Transform.rotateAroundX(90),
                Mat4Transform.scale(SCREEN_WIDTH, 1f, SCREEN_HEIGHT))));
        screen = makeScreen(gl, "phoneScreen", textures, screenMatrix);
        
        homeScreen = screen.getMaterial();
        messageScreen = new Material(new Vec3(1, 1, 1), new Vec3(1, 1, 1), new Vec3(0.4f, 0.4f, 0.4f), 64f);
        messageScreen.setDiffuseMap(textures.get("temp"));
        messageScreen.setEmissionMap(textures.get("temp")); 
        
        stand = makePhone(gl, "phoneStand", standCol,
            place(modelMatrix, 0, (-PHONE_HEIGHT / 2) - (STAND_HEIGHT / 2), BACK_DEPTH / 2, STAND_WIDTH, STAND_HEIGHT, STAND_DEPTH),
            null, NONE, NONE
        );
    }

    // Helper method to translate the phone
    private Mat4 place(Mat4 parent, float tx, float ty, float tz, float sx, float sy, float sz) {
        return Mat4.multiply(parent,
            Mat4.multiply(Mat4Transform.translate(tx, ty, tz), Mat4Transform.scale(sx, sy, sz)));
    }

    public void setRobotNear(boolean near) {
        if (near != showingMessage) {
            showingMessage = near;
            screen.setMaterial(near ? messageScreen : homeScreen);
        }
    }

    private Model makePhone(
        GL3 gl, String name, Vec3 colour, Mat4 m,
        Texture texture, Vec3 texFace, Vec3 innerFace) {

        return makePhone(gl, name, colour, m,
            texture, texFace, innerFace,
            0f, 0f, 1f, 1f
        );
    }

    private Model makePhone( //overloaded previous method to accomodate diff textures
        GL3 gl, String name, Vec3 colour, Mat4 m, Texture texture, Vec3 texFace, Vec3 innerFace,
        float uMin, float vMin, float uMax, float vMax) {

        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_phone.txt");
        
        shader.use(gl);
        shader.setVec3(gl, "texFace", texFace);
        shader.setVec3(gl, "innerFace", innerFace);
        shader.setVec3(gl, "uvMin", new Vec3(uMin, vMin, 0));
        shader.setVec3(gl, "uvMax", new Vec3(uMax, vMax, 0));

        Material material = new Material(colour, colour, new Vec3(0.2f, 0.2f, 0.2f), 32f);

        if (texture != null) {
            material.setDiffuseMap(texture);
        }

        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    private Model makeScreen(
        GL3 gl, String name, TextureLibrary textures, Mat4 m) {

        Mesh mesh = new Mesh(gl, Plane.vertices, Plane.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_screen.txt");
        Material material = new Material(new Vec3(1, 1, 1), new Vec3(1, 1, 1), new Vec3(0.4f, 0.4f, 0.4f), 64f);
        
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
