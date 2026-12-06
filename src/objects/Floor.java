package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * Flooring for the 3 areas. 
 * First area (left) has a wooden lattice flooring
 * Second area (middle) tbd*
 * Third area (right) marble repeating tile flooring, with specular map for shiny
 * 
 * @author Emily Huang
 */

public final class Floor extends SceneObject {

    private static final float WIDTH = 75f; 
    private static final float SECTION_WIDTH = WIDTH/3; 
    private static final float DEPTH = 30f; 
    private static final float THICKNESS = 0.5f;

    private Model[] floors = new Model[3];

    public Floor(GL3 gl, Light light, Camera camera, TextureLibrary textures, Mat4 modelMatrix) {
        super(light, camera, textures);

        Shader woodShader   = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_floor_01.txt");
        Shader plainShader  = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_standard_d.txt");
        Shader marbleShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_floor_03.txt");

        // First area: wooden lattice flooring
        floors[0] = makeCube(
            gl, "floorRoom1", 
            sectionMatrix(modelMatrix, 0), 
            woodShader, MaterialConstants.woodFloor,"wood"
        );
        
        // Second area: grassy stone
        floors[1] = makeCube(
            gl, "floorRoom2", 
            sectionMatrix(modelMatrix, 1), 
            plainShader, MaterialConstants.grassFloor, "stone"
        );
        
        // Third room: marble tile flooring with specular map
        floors[2] = makeCube(
            gl, "floorRoom3", 
            sectionMatrix(modelMatrix, 2), 
            marbleShader, MaterialConstants.marbleFloor, "tile", "tile_specular"
        );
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

    public void render(GL3 gl) {
        for (Model f : floors) {
            f.render(gl);
        }
    }
}


