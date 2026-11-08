package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * Flooring for the 3 rooms. 
 * First room (left) has a wooden lattice flooring
 * Second room (middle) tbd*
 * Third room (right) stone tiles? to match stone statue, also tbd
 * 
 * @author Emily Huang
 * @version 1.0 (08/11/2026)
 */

public final class Floor {

    private Light light;
    private Camera camera;

    private static final float WIDTH = 75f; 
    private static final float SECTION_WIDTH = WIDTH/3; 
    private static final float DEPTH = 30f; 
    private static final float THICKNESS = 0.5f;

    private Model[] floors = new Model[3];

    public Floor(GL3 gl, Light light, Camera camera, TextureLibrary textures, Mat4 modelMatrix) {

        this.light = light; 
        this.camera = camera; 
        Vec3 temp = new Vec3(1.0f, 1.0f, 1.0f); // temp white colour

        // First room: 
        floors[0] = makeFloor1(
            gl, "floorRoom1", textures.get("wood"),
            sectionMatrix(modelMatrix, 0));
        // Second room: 
        floors[1] = makeColouredSection(
            gl, "floorRoom2", new Vec3(0.6f, 0.6f, 0.6f),
            sectionMatrix(modelMatrix, 1));
        // Third room: 
        floors[2] = makeColouredSection(
            gl, "floorRoom3", new Vec3(0.4f, 0.4f, 0.4f),
            sectionMatrix(modelMatrix, 2));
    }

    private Mat4 sectionMatrix(Mat4 parent, int i) {
        float x = (-WIDTH / 2) + SECTION_WIDTH * (i + 0.5f);
        return Mat4.multiply(
            parent, 
            Mat4.multiply(
                Mat4Transform.translate(x, -THICKNESS/2, 0),
                Mat4Transform.scale(SECTION_WIDTH, THICKNESS, DEPTH)
            )
        );
    }
    
    // temp for plain colour
    private Model makeColouredSection(GL3 gl, String name, Vec3 colour, Mat4 m) {
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Shader shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Material material = new Material(colour, colour, new Vec3(0.1f, 0.1f, 0.1f), 16f);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    // Floor 1 texture
    private Model makeFloor1(GL3 gl, String name, Texture diffuse, Mat4 m) {
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Shader shader = new Shader(
            gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_floor_01.txt");
        Material material = new Material(
            new Vec3(1, 1, 1), 
            new Vec3(1, 1, 1), 
            new Vec3(0.5f, 0.5f, 0.5f), 
            50f
        );
        material.setDiffuseMap(diffuse);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    public void render(GL3 gl) {
        for (Model f : floors) {
            f.render(gl);
        }
    }
}


