import gmaths.*;
import input.*;
import model.*;
import objects.*;

import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.*;
import com.jogamp.opengl.util.awt.*;
import com.jogamp.opengl.util.glsl.*;

import com.jogamp.opengl.util.texture.*;

/**
 * 
 * Robbie_GLEventListener
 * 
 * Template copied from materials provided from tutorial. 
 * Rest of the code is my own and will be labelled. 
 * @author Emily Huang
 * @version 1.0
 */

public class Robbie_GLEventListener implements GLEventListener {
    private Camera camera;

    public Robbie_GLEventListener(Camera camera) {
        this.camera = camera;
        this.camera.setPosition(new Vec3(-20,15,25));
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL3 gl = drawable.getGL().getGL3();
        System.err.println("Chosen GLCapabilities: " + drawable.getChosenGLCapabilities());
        gl.glClearColor(0f, 0f, 0f, 1f);
        gl.glClearDepth(1.0f);
        gl.glClearDepth(1.0f);
        gl.glEnable(GL.GL_DEPTH_TEST);
        gl.glDepthFunc(GL.GL_LESS);
        gl.glFrontFace(GL.GL_CCW);
        gl.glEnable(GL.GL_CULL_FACE);
        gl.glCullFace(GL.GL_BACK); 
        initialise(gl);
        startTime = getSeconds();
    }

    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL3 gl = drawable.getGL().getGL3();
        gl.glViewport(x, y, width, height);
        float aspect = (float)width/(float)height;
        Mat4 p = Mat4Transform.perspective(45, aspect);
        camera.setPerspectiveMatrix(p);
    }

    public void display(GLAutoDrawable drawable) {
        GL3 gl = drawable.getGL().getGL3();
        render(gl);
    }

    public void dispose(GLAutoDrawable drawable) {
        // GL3 gl = drawable.getGL().getGL3();
        // gl.glDeleteBuffers(1, vertexBufferId, 0);
        // gl.glDeleteVertexArrays(1, vertexArrayId, 0);
        // gl.glDeleteBuffers(1, elementBufferId, 0);
    }


    // SCENE: 
    
    private Model leftWall, backWall, rightWall, middleLeftL, middleLeftR, middleLeftT, middleRightL, middleRightR, middleRightTop;
    private Phone phone;
    private Floor floor; 
    private Light light;

    private TextureLibrary textures;

    private static final float ROOM_WIDTH = 75f;
    private static final float ROOM_DEPTH = 30f;
    private static final float WALL_HEIGHT = 18f;
    private static final float THICKNESS = 0.5f;

    private static final float OPENING_WIDTH = 25f; 
    private static final float OPENING_HEIGHT = 16.5f; 
    private static final float DIVX = ROOM_WIDTH / 6;

    public void render(GL3 gl) {
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        light.render(gl);
        floor.render(gl);
        leftWall.render(gl);
        backWall.render(gl);
        rightWall.render(gl);
        phone.render(gl);
        middleLeftL.render(gl);
        middleLeftR.render(gl);
        middleLeftT.render(gl);
        middleRightL.render(gl);
        middleRightR.render(gl);
        middleRightTop.render(gl);
    }

    public void initialise(GL3 gl) {
        textures = new TextureLibrary();
        textures.add(gl, "temp", "assets/textures/temp.jpg");
        textures.add(gl, "screen", "assets/textures/screen1.png");
        textures.add(gl, "wood", "assets/textures/wood.png");
        textures.add(gl, "phone_back", "assets/textures/phone2.png");
        textures.add(gl, "phone_front", "assets/textures/phone1.png");
        
        light = new Light(gl, camera);
        light.setPosition(new Vec3(0f, 23f, 5f));

        leftWall = makeLeftWall(gl);
        backWall = makeBackWall(gl);
        rightWall = makeRightWall(gl);

        float backZ = -ROOM_DEPTH / 2 + THICKNESS / 2;
        float frontZ = ROOM_DEPTH / 2;                
        float openBack = -OPENING_WIDTH / 2;
        float openFront = OPENING_WIDTH / 2;

        middleLeftL = makeDividerPiece(gl, "middleLeftL", -DIVX, backZ, openBack, 0, WALL_HEIGHT);
        middleLeftR = makeDividerPiece(gl, "middleLeftR", -DIVX, openFront, frontZ, 0, WALL_HEIGHT);
        middleLeftT = makeDividerPiece(gl, "middleLeftT", -DIVX, openBack, openFront, OPENING_HEIGHT, WALL_HEIGHT);
        middleRightL = makeDividerPiece(gl, "middleRightL", DIVX, backZ, openBack, 0, WALL_HEIGHT);
        middleRightR = makeDividerPiece(gl, "middleRightR", DIVX, openFront, frontZ, 0, WALL_HEIGHT);
        middleRightTop = makeDividerPiece(gl, "middleRightTop", DIVX, openBack, openFront, OPENING_HEIGHT, WALL_HEIGHT);

        phone = new Phone(
            gl, light, camera, textures,
            Mat4Transform.translate(-25f, 6.1f, -7.8f)
        );

        floor = new Floor(
            gl, light, camera, textures,
             Mat4Transform.translate(0,0,0)
        );
    }

    // Helper method to create a cube.
    private Model makeCube(GL3 gl, String name, Vec3 colour, Mat4 modelMatrix) {
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Shader shader = new Shader(
            gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Material material = new Material(
            colour, colour, new Vec3(0.2f, 0.2f, 0.2f), 32.0f);
        return new Model(name, mesh, modelMatrix, shader, material, new Renderer(), light, camera);
    }

    // Method to create a sphere
    private Model makeSphere(GL3 gl) {
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Vec3 colour = new Vec3(0.2f, 0.4f, 0.8f);
        Material material = new Material(colour, colour, new Vec3(0.3f, 0.3f, 0.3f), 32.0f);
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(-3, 1, 2),
            Mat4Transform.scale(2, 2, 2));
        return new Model("sphere", mesh, m, shader, material, new Renderer(), light, camera);
    }

    private Model makeLeftWall(GL3 gl) {
        Mat4 m = Mat4.multiply(
        Mat4Transform.translate(-ROOM_WIDTH / 2, WALL_HEIGHT / 2, 0),
        Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH));
        return makeCube(gl, "leftWall", new Vec3(0.8f, 0.8f, 0.8f), m);
    }

    private Model makeBackWall(GL3 gl) {
        Mat4 m = Mat4.multiply(
        Mat4Transform.translate(0, WALL_HEIGHT / 2, -ROOM_DEPTH / 2),
        Mat4Transform.scale(ROOM_WIDTH, WALL_HEIGHT, THICKNESS));
        return makeCube(gl, "backWall", new Vec3(0.8f, 0.8f, 0.8f), m);
    }

    private Model makeRightWall(GL3 gl) {
        Mat4 m = Mat4.multiply(
        Mat4Transform.translate(ROOM_WIDTH / 2, WALL_HEIGHT / 2, 0),
        Mat4Transform.scale(THICKNESS, WALL_HEIGHT, ROOM_DEPTH));
        return makeCube(gl, "rightWall", new Vec3(0.8f, 0.8f, 0.8f), m);
    }

    // make room dividers
    private Model makeDividerPiece(GL3 gl, String name, float x, float zMin, float zMax, float yMin, float yMax) {
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(x, (yMin + yMax) / 2, (zMin + zMax) / 2),
            Mat4Transform.scale(THICKNESS, yMax - yMin, zMax - zMin));
        return makeCube(gl, name, new Vec3(0.8f, 0.8f, 0.8f), m);
    }

    //time
    private double startTime;

    private double getSeconds() {
        return System.currentTimeMillis()/1000.0;
    }

    private int NUM_RANDOMS = 1000;
    private float[] randoms;
    
    private void createRandomNumbers() {
        randoms = new float[NUM_RANDOMS];
        for (int i=0; i<NUM_RANDOMS; ++i) {
        randoms[i] = (float)Math.random();
        }
    }
}
