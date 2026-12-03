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
        // I have increased the perspective distance to stop objects dissapearing in the distance
        Mat4 p = Mat4Transform.perspective(45, aspect, 0.5f, 250f);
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
    
    private Model leftWall, rightWall, backLeft, backRight;
    private Phone phone;
    private Floor floor; 
    private Light light;
    private Light spotLight;
    private Outside outside;
    private AreaTwo areaTwo; 
    private AreaThree areaThree;
    private Robot robbie;

    private TextureLibrary textures;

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

    public void render(GL3 gl) {
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        double elapsed = getSeconds() - startTime;
        outside.update(elapsed);
        areaThree.update(elapsed);

        // General:
        light.render(gl);
        floor.render(gl);
        rightWall.render(gl);
        backLeft.render(gl);
        backRight.render(gl);
        robbie.render(gl);

        // Area 1:
        leftWall.render(gl);
        phone.render(gl);

        // Area 2:
        // so can see both sides of a plane inside area 2
        gl.glDisable(GL.GL_CULL_FACE);
        areaTwo.render(gl);
        outside.render(gl);
        gl.glEnable(GL.GL_CULL_FACE); 

        // Area 3:
        areaThree.render(gl);
        rightWall.render(gl);
    }

    public void initialise(GL3 gl) {
        textures = new TextureLibrary();
        textures.add(gl, "temp", "assets/textures/temp.jpg");
        textures.add(gl, "screen", "assets/textures/screen1.png");
        textures.add(gl, "wood", "assets/textures/wood.png");
        textures.add(gl, "tile", "assets/textures/tile.png");
        textures.add(gl, "stone", "assets/textures/stone.png");
        textures.add(gl, "tile_specular", "assets/textures/tile_specular.png");
        textures.add(gl, "phone_front", "assets/textures/phone.png");
        textures.add(gl, "out_wall", "assets/textures/outwall.png");
        textures.add(gl, "out_sky", "assets/textures/outsky.png");
        textures.add(gl, "out_floor", "assets/textures/outfloor.png");
        textures.add(gl, "window", "assets/textures/window.png");
        textures.add(gl, "vine1", "assets/textures/vine1.png");
        textures.add(gl, "pillar1", "assets/textures/pillar1.png");
        textures.add(gl, "pillar2", "assets/textures/pillar2.png");
        textures.add(gl, "wall1", "assets/textures/wall1.png");
        textures.add(gl, "statue", "assets/textures/statue.png");
        textures.add(gl, "front_grass", "assets/textures/frontgrass.png");
        textures.add(gl, "butterfly", "assets/textures/butterfly.png");
        textures.add(gl, "back_tree1", "assets/textures/backtree1.png");
        textures.add(gl, "back_tree2", "assets/textures/backtree2.png");

        light = new Light(gl, camera);
        light.setPosition(new Vec3(0f, 25f, 5f));

        spotLight = new Light(gl, camera);
        spotLight.setMaterial(new Material(
            new Vec3(0f, 0f, 0f), 
            new Vec3(1f, 0.95f, 0.75f), 
            new Vec3(1f, 0.95f, 0.75f), 
            32f
        ));

        Renderer.spotLight = spotLight;

        leftWall = makeWall(
            gl, "leftWall", -ROOM_WIDTH / 2, WALL_HEIGHT / 2, 0, THICKNESS, WALL_HEIGHT, ROOM_DEPTH
        );
        rightWall = makeWall(
            gl, "rightWall", ROOM_WIDTH / 2, WALL_HEIGHT / 2, 0, THICKNESS, WALL_HEIGHT, ROOM_DEPTH
        );
        backLeft  = makeWall(
            gl, "backLeft",  -sideX, WALL_HEIGHT / 2, backZ, sideW, WALL_HEIGHT, THICKNESS
        );
        backRight = makeWall(
            gl, "backRight",  sideX, WALL_HEIGHT / 2, backZ, sideW, WALL_HEIGHT, THICKNESS
        );

        phone = new Phone(
            gl, light, camera, textures,
            Mat4Transform.translate(-25f, 6.1f, -7.8f)
        );

        floor = new Floor(
            gl, light, camera, textures,
             Mat4Transform.translate(0,0,0)
        );

        outside = new Outside(
            gl, light, camera, textures,
            0f, WINDOW_BOTTOM, WINDOW_WIDTH, WINDOW_HEIGHT, 
            -ROOM_DEPTH / 2 - THICKNESS / 2
        );

        areaTwo = new AreaTwo(gl, light, camera, textures);

        areaThree = new AreaThree(gl, light, camera, textures);
        areaThree.setSpotLight(spotLight);

        robbie = new Robot(gl, light, camera, textures);
        robbie.setPosition(-20f, 5f);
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

    private Model makeWall(GL3 gl, String name, float cx, float cy, float cz, float w, float h, float d) {
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(cx, cy, cz),
            Mat4Transform.scale(w, h, d));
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
