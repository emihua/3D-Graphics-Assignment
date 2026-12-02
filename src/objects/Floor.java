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
 * Third room (right) marble repeating tile flooring, with specular map for shiny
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
        Shader plainShader  = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");
        Shader marbleShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_floor_03.txt");


        Vec3 temp = new Vec3(1.0f, 1.0f, 1.0f); // temp white colour

        // First area: wooden lattice flooring
        floors[0] = makeTexturedCube(gl, "floorRoom1", sectionMatrix(modelMatrix, 0), woodShader, "wood");
        floors[0].getMaterial().setSpecular(0.5f, 0.5f, 0.5f);
        floors[0].getMaterial().setShininess(50f);
        
        // Second area: grassy stone
        floors[1] = makePlainCube(gl, "floorRoom2", sectionMatrix(modelMatrix, 1),
            new Vec3(0.6f, 0.6f, 0.6f), plainShader);floors[1] = makePlainCube(gl, "floorRoom2", sectionMatrix(modelMatrix, 1),
            new Vec3(0.6f, 0.6f, 0.6f), plainShader);
        
        // Third room: marble tile flooring with specular map
        floors[2] = makeTexturedCube(gl, "floorRoom3", sectionMatrix(modelMatrix, 2), marbleShader, "tile");
        floors[2].getMaterial().setSpecularMap(textures.get("tile_specular"));
        floors[2].getMaterial().setSpecular(1f, 1f, 1f);
        floors[2].getMaterial().setShininess(20f);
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


