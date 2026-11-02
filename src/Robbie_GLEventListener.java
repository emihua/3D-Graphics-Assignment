import gmaths.*;
import input.*;
import model.*;
import room.Floor;
import room.LeftWall;

import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.*;
import com.jogamp.opengl.util.awt.*;
import com.jogamp.opengl.util.glsl.*;

import com.jogamp.opengl.util.texture.*;

public class Robbie_GLEventListener implements GLEventListener {
    private Camera camera;

    public Robbie_GLEventListener(Camera camera) {
        this.camera = camera;
        this.camera.setPosition(new Vec3(10,15,35)); // to be changed when scene is implemented. 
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
        gl.glFrontFace(GL.GL_CCW);    // default is 'CCW'
        gl.glEnable(GL.GL_CULL_FACE); // default is 'not enabled'
        gl.glCullFace(GL.GL_BACK);    // default is 'back', assuming CCW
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


    //------------------------------
    // THE SCENE
    //------------------------------

    public void render(GL3 gl) {
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        light.render(gl);
        floor.render(gl);
        leftWall.render(gl);
    }
    
    private Model floor, leftWall; //, rightWall, backWall; // phone, window, tree, etc. to be added later
    private Light light;

    //private TextureLibrary textureLib;

    public void initialise(GL3 gl) {
        //textureLib = new TextureLibrary(gl);
        light = new Light(gl, camera);
        floor = makeFloor(gl);
        leftWall = makeLeftWall(gl);
    }


    private Model makeFloor(GL3 gl) {
        Mesh mesh = new Mesh(gl, Floor.VERTICES, Floor.INDICES);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Material material = new Material(new Vec3(0.6f, 0.5f, 0.4f), new Vec3(0.6f, 0.5f, 0.4f),
                                        new Vec3(0.2f, 0.2f, 0.2f), 32.0f);
        return new Model("floor", mesh, new Mat4(1), shader, material, new Renderer(), light, camera);
    }

    private Model makeLeftWall(GL3 gl) {
        Mesh mesh = new Mesh(gl, LeftWall.VERTICES, LeftWall.INDICES);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Material material = new Material(new Vec3(0.8f, 0.8f, 0.8f), new Vec3(0.8f, 0.8f, 0.8f),
                                        new Vec3(0.2f, 0.2f, 0.2f), 32.0f);
        Mat4 modelMatrix = Mat4Transform.translate(-Floor.WIDTH / 2, 0, 0); // adjust once you see it
        return new Model("leftWall", mesh, modelMatrix, shader, material, new Renderer(), light, camera);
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
