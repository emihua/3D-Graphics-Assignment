package objects;

import gmaths.*;
import input.Camera;
import model.*;

import java.util.ArrayList;

import com.jogamp.opengl.*;
/**
 * 
 * Outside scene from the window.
 * To give an illustion of daytime, everything here has full ambient and 
 * diffuse, so they are always bright, even when the world light is turned off.
 * 
 * @author Emily Huang
 */

public final class Outside extends SceneObject{

    private static final float WIDTH_SCALE = 4f;
    private static final float DEPTH_SCALE = 3.2f;
    private static final float HEIGHT_ABOVE = 0.1f;

    private Shader shader;

    private Butterfly[] butterflies;
    private ArrayList<Model> planes = new ArrayList<>();

    private float winCenterX, frontZ, boxW, groundY = 0f;

    public Outside (
        GL3 gl, Light light, Camera camera, TextureLibrary textures, 
        float winCenterX, float winBottom, float winWidth, float winHeight, 
        float frontZ) {
        
        super(light, camera, textures);
        
        shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_outside.txt");

        this.winCenterX = winCenterX;
        this.frontZ = frontZ;

        boxW = winWidth * WIDTH_SCALE;
        float boxD = winWidth * DEPTH_SCALE;
        float topY = winBottom + winHeight + winHeight * HEIGHT_ABOVE;
        float boxH = topY - groundY;
        float backZ = frontZ - boxD;
        float midZ  = frontZ - boxD / 2f;
        float midY  = groundY + boxH / 2f;
        Mat4 upright = Mat4Transform.rotateAroundX(90);

        addPlane( // back wall of skybox
            gl, "outBack","out_wall",
            winCenterX,  midY, backZ, upright, boxW, boxH
        );
        addPlane( // left wall of skybox
            gl, "outLeft", "out_wall",  
            winCenterX - boxW / 2f, midY, midZ,
            Mat4.multiply(
                Mat4Transform.rotateAroundY(90), 
                upright
            ), 
            boxD, boxH
        );
        addPlane( // right wall of skybox
            gl, "outRight", "out_wall", 
            winCenterX + boxW / 2f, midY, midZ,
            Mat4.multiply(
                Mat4Transform.rotateAroundY(-90), 
                upright
            ), 
            boxD, boxH
        );
        addPlane( // roof of skybox
            gl, "outTop", "out_sky", 
            winCenterX, topY, midZ,
            Mat4Transform.rotateAroundX(180), 
            boxW, boxD
        );
        addPlane( // floor of skybox
            gl, "outGround", "out_floor",
            winCenterX, groundY, midZ,
            new Mat4(1), boxW, boxD
        );

        addWrappedLayer( // dark coloured grass in front of window
            gl, "frontGrass", "front_grass",
            25f, 7f, 3.5f, 0f
        );
        addLayer( // dark coloured vines in front of window
            gl, "vines", "out_vines",
            22f, 14f, 3.5f, topY - 14f - 2f
        );
        addWrappedLayer( // lighter coloured grass behind front grass
            gl, "lightGrass1", "back_grass",
            25f, 7.5f, 6.5f, 0f
        );
        addLayer( // statue behind grass
            gl, "statue", "statue",
            10f, 14f, 10f, 2f
        );
        addWrappedLayer( // darker grass layer behind statue
            gl, "lightGrass2", "back_grass1",
            30f, 8f, 12f, 0f
        );
        addLayer( // bushes behind statue
            gl, "bushes", "bushes", 
            30f, 10f, 16.5f, 0f
        );
        addLayer(
            gl, "bushesL", "bushes", 
            30f, 10f, 20f, 0f, -18f
        );
        addLayer(
            gl, "bushesR", "bushes",
            30f, 10f, 20f, 0f,  18f
        );
        addWrappedLayer( // dark grass in front of trees
            gl, "midGrass", "front_grass",
            60f,  10f, 23f, 0f
        );
        addWrappedLayer( // light trees in the background
            gl, "backTree2", "back_tree2", 
            50f,  25f, 25f, 0f
        );
        addWrappedLayer( // darker trees in the background
            gl, "backTree1", "back_tree1",
             60f,  25f, 35f, 0f
        );

        Vec3 statueCentre = new Vec3(winCenterX, 0f, frontZ - 10f);
        butterflies = new Butterfly[5];
        for (int i = 0; i < butterflies.length; i++) {
            butterflies[i] = new Butterfly(gl, light, camera, textures, shader, "butterfly",
                statueCentre, 4f + i, 8f + i * 1.5f);
        }

    }

    private void addPlane(
        GL3 gl, String name, String texName,float x, float y, float z, 
        Mat4 rotation, float width, float height) {
        
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(x, y, z),
            Mat4.multiply(
                rotation, 
                Mat4Transform.scale(width * 1.01f, 1f, height * 1.01f)
            )
        );

        planes.add(
            makePlane(
                gl, name, m, shader, MaterialConstants.outside, texName
            )
        );
    }

    private void addLayer(
        GL3 gl, String name, String texName, float width, float height, 
        float distance, float raise) {
        
        addLayer(gl, name, texName, width, height, distance, raise, 0f);
    }

    private void addLayer(
        GL3 gl, String name, String texName, float width, float height, 
        float distance, float raise, float offsetX) {
        
        addPlane(
            gl, name, texName,
            winCenterX + offsetX, groundY + raise + height / 2f, frontZ - distance,
            Mat4Transform.rotateAroundX(90), width, height
        );
    }

    private void addWrappedLayer(
        GL3 gl, String name, String texName,
        float width, float height, float distance, float raise) {
    
        float z = frontZ - distance;
        float y = groundY + raise + height / 2f;

        float edgeX = width / 2f; // where middle piece ends
        float sideDX = boxW / 2f - edgeX;
        float sideDZ = distance;
        float sideLen = (float) Math.sqrt(sideDX * sideDX + sideDZ * sideDZ);
        float sideAng = (float) Math.toDegrees(Math.atan2(sideDZ, sideDX));
        float sideCX = edgeX + sideDX / 2f; // centre for side pieces
        float sideCZ = z + distance / 2f;

        Mat4 upright = Mat4Transform.rotateAroundX(90);
        addPlane(gl, name, texName, winCenterX, y, z, upright, width, height);
        addPlane(
            gl, name + "L", texName, winCenterX - sideCX, y, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(sideAng), upright), 
            sideLen, height
        );
        addPlane(
            gl, name + "R", texName, winCenterX + sideCX, y, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-sideAng), upright), 
            sideLen, height
        );
    }

    public void update(double time) {
        for (Butterfly b : butterflies) b.update(time);
    }

    public void render(GL3 gl) {
        for (Model p : planes) p.render(gl);
        for (Butterfly b : butterflies) b.render(gl);
    }
}
