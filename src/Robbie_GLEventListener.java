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
 * Listener class for the OpenGL window.
 * 
 * Template copied from tutorial materals provided by Dr Steve Maddock.
 * Rest of the code is my own and will be labelled. 
 * TODO: label the code that is mine
 * @author Emily Huang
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


    // Scene objects: 
    private Phone phone;
    private Floor floor; 
    private Light light;
    private Light spotLight;
    private Outside outside;
    private AreaTwo areaTwo; 
    private AreaThree areaThree;
    private Robot robbie;
    private Walls wall;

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
    float topH = WALL_HEIGHT - WINDOW_BOTTOM - WINDOW_HEIGHT;      
    float topY = WINDOW_BOTTOM + WINDOW_HEIGHT + topH / 2f;        
    float backZ = -ROOM_DEPTH / 2;

    public void render(GL3 gl) {
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        double elapsed = getSeconds() - startTime;
        outside.update(elapsed);
        areaThree.update(elapsed);
        if (MyKeyboardInput.robotReset) {
            robbie.reset();
            MyKeyboardInput.robotStart = false;
            MyKeyboardInput.robotReset = false;
        }
        if (MyKeyboardInput.robotStart) {
            robbie.start();
            MyKeyboardInput.robotStart = false;
        }
        robbie.update(elapsed);

        // Check world light on/off
        light.setMaterial(
            MyKeyboardInput.worldOn ? MaterialConstants.dullWhiteLightSource : MaterialConstants.worldLightOff
        );
        if (MyKeyboardInput.worldOn) {
            light.render(gl);
        }

        // Proximity check for phone: 
        float toPhoneX = robbie.getX() - (-25f);
        float toPhoneZ = robbie.getZ() - (-7.8f);
        float phoneDistance = (float) Math.sqrt(toPhoneX * toPhoneX + toPhoneZ * toPhoneZ);
        phone.setRobotNear(phoneDistance < 8.5f);

        // Proximity check for statue
        float toStatueX = robbie.getX() - 25f;
        float toStatueZ = robbie.getZ() - (-7.8f);
        float statueDistance = (float) Math.sqrt(toStatueX * toStatueX + toStatueZ * toStatueZ);
        areaThree.setRobotNear(statueDistance < 7f);

        // General:
        //light.render(gl);
        floor.render(gl);
        wall.render(gl);
        robbie.render(gl);

        // Area 1:
        phone.render(gl);

        // Area 2:
        // so can see both sides of a plane inside area 2
        gl.glDisable(GL.GL_CULL_FACE);
        areaTwo.render(gl);
        outside.render(gl);
        gl.glEnable(GL.GL_CULL_FACE); 

        // Area 3:
        areaThree.render(gl);
    }

    public void initialise(GL3 gl) {
        textures = new TextureLibrary();

        // area 1: phone screen, phone body, wood floor tile
        textures.add(gl, "phone", "assets/textures/phone.png");
        textures.add(gl, "phone_specular", "assets/textures/phone_specular.png");
        textures.add(gl, "phone_emission", "assets/textures/phone_emission.png");
        textures.add(gl, "phone_message_emission", "assets/textures/phone_message_emission.png");
        textures.add(gl, "wood", "assets/textures/wood.png");
        textures.add(gl, "wood_specular", "assets/textures/wood_specular.png");

        // area 2: grass floor, window frame, pillars, vines, grass planes
        textures.add(gl, "grass", "assets/textures/grass.png");
        textures.add(gl, "window", "assets/textures/window.png");
        textures.add(gl, "vine1", "assets/textures/vine1.png");
        textures.add(gl, "vine2", "assets/textures/vine2.png");
        textures.add(gl, "pillar1", "assets/textures/pillar1.png");
        textures.add(gl, "pillar2", "assets/textures/pillar2.png");
        textures.add(gl, "wall1", "assets/textures/wall1.png");
        textures.add(gl, "grass1", "assets/textures/grass1.png");
        textures.add(gl, "grass2", "assets/textures/grass2.png");
        textures.add(gl, "grass3", "assets/textures/grass3.png");
    
        // area 3: tile flooring, statue faces
        textures.add(gl, "tile", "assets/textures/tile.png");
        textures.add(gl, "tile_specular", "assets/textures/tile_specular.png");
        textures.add(gl, "stone_face", "assets/textures/stone_face.png");
        textures.add(gl, "stone_face_change", "assets/textures/stone_face_change.png");

        // robot: head, body, tail
        textures.add(gl, "robot_head", "assets/textures/robot_head.png");
        textures.add(gl, "robot_body", "assets/textures/robot_body.png");
        textures.add(gl, "robot_tail", "assets/textures/robot_tail.png");

        // outside: layers of trees, bushes, grass, vines, statue
        textures.add(gl, "out_wall", "assets/textures/outwall.png");
        textures.add(gl, "out_sky", "assets/textures/outsky.png");
        textures.add(gl, "out_floor", "assets/textures/outfloor.png");
        textures.add(gl, "statue", "assets/textures/statue.png");
        textures.add(gl, "front_grass", "assets/textures/frontgrass.png");
        textures.add(gl, "back_grass", "assets/textures/backgrass.png");
        textures.add(gl, "back_grass1", "assets/textures/backgrass1.png");
        textures.add(gl, "butterfly", "assets/textures/butterfly.png");
        textures.add(gl, "back_tree1", "assets/textures/backtree1.png");
        textures.add(gl, "back_tree2", "assets/textures/backtree21.png");
        textures.add(gl, "bushes", "assets/textures/bushes.png");
        textures.add(gl, "out_vines", "assets/textures/outsidevines.png");

        light = new Light(gl, camera);
        light.setPosition(new Vec3(0f, 24.8f, 5f));

        spotLight = new Light(gl, camera);
        spotLight.setMaterial(MaterialConstants.spotLight);

        Renderer.spotLight = spotLight;

        wall = new Walls(gl, light, camera, textures);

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
    }

    private double startTime;

    private double getSeconds() {
        return System.currentTimeMillis()/1000.0;
    }   
}
