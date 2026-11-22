package objects;

import gmaths.*;
import input.Camera;
import model.*;
import com.jogamp.opengl.*;
/**
 * 
 * Outside scene from the window. 
 * Made up of 5 planes acting as a skybox.
 * This scene is supposed to be a museum garden view featuring a stone statue. 
 * The trees, statue and butterflies are all billboards at varying distances. 
 * Tree leaves blow in the wind. 
 */

public final class Outside extends SceneObject{

    private static final float WIDTH_SCALE = 4f;    // box width = window width * this
    private static final float DEPTH_SCALE = 3.2f;    // box depth = window width * this
    private static final float HEIGHT_ABOVE = 0.1f; // extra height above the window, as a fraction of window height

    private Shader shader;

    private Butterfly[] butterflies;

    private Model back, left, right, top, bottom, windowFrame, statue, frontGrass1, 
        frontGrass2, frontGrass3, backTree1, backTree2, backTree3, backgrass1, backgrass2;

    public Outside (
        GL3 gl, Light light, Camera camera, TextureLibrary textures, float winCenterX, float winBottom, float winWidth, float winHeight, float frontZ) {

        super(light, camera, textures);

        shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_outside.txt");

        float boxW = winWidth * WIDTH_SCALE;
        float boxD = winWidth * DEPTH_SCALE;
        float groundY = 0f;
        float topY = winBottom + winHeight + winHeight * HEIGHT_ABOVE;
        float boxH = topY - groundY;

        float backZ = frontZ - boxD;
        float midZ = frontZ - boxD / 2f;
        float midY = groundY + boxH / 2f;
        float leftX = winCenterX - boxW / 2f;
        float rightX = winCenterX + boxW / 2f;

        float winCenterY = winBottom + winHeight / 2f;

        back = makePlane(gl, "outBack", "out_wall",
            winCenterX, midY, backZ, Mat4Transform.rotateAroundX(90), boxW, boxH);
        left = makePlane(gl, "outLeft", "out_wall",
            leftX, midY, midZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(90), Mat4Transform.rotateAroundX(90)),
            boxD, boxH
        );
        right = makePlane(gl, "outRight", "out_wall",
            rightX, midY, midZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-90), Mat4Transform.rotateAroundX(90)),
            boxD, boxH
        );
        top = makePlane(gl, "outTop", "out_sky",
            winCenterX, topY, midZ, Mat4Transform.rotateAroundX(180), boxW, boxD);
        bottom = makePlane(gl, "outGround", "out_floor",
            winCenterX, groundY, midZ, Mat4Transform.rotateAroundX(0), boxW, boxD);

        windowFrame = makeWindowFrame(gl, winCenterX, winCenterY, frontZ + 0.3f, winWidth, winHeight);
        
        // Statue
        float statueH = 14f;                  
        float statueW = 10f;                     
        float statueX = winCenterX;      
        float statueZ = frontZ -12f;            
        statue = makePlane(gl, "outStatue", "statue",
            statueX, groundY + statueH / 2f + 2f, statueZ,
            Mat4Transform.rotateAroundX(90), statueW, statueH);

        // Grass
        float grassH = 7f;
        float grassW = 25f;
        float grassX = winCenterX;
        float grassZ = frontZ - 5.2f; 

        float edgeX   = grassW / 2f;              
        float sideDX  = boxW / 2f - edgeX;         
        float sideDZ  = frontZ - grassZ;             
        float sideLen = (float) Math.sqrt(sideDX * sideDX + sideDZ * sideDZ);
        float sideAng = (float) Math.toDegrees(Math.atan2(sideDZ, sideDX));

        float sideCX = edgeX + sideDX / 2f;          
        float sideCZ = (grassZ + frontZ) / 2f;
       
        frontGrass1 = makePlane(gl, "frontGrass1", "front_grass", 
            grassX, groundY + grassH / 2f, grassZ, 
            Mat4Transform.rotateAroundX(90), grassW, grassH
        );
        frontGrass2 = makePlane(gl, "frontGrass2", "front_grass", 
            winCenterX - sideCX, groundY + grassH / 2f, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(sideAng), Mat4Transform.rotateAroundX(90)),
            sideLen, grassH
        );
        frontGrass3 = makePlane(gl, "frontGrass3", "front_grass", 
            winCenterX + sideCX, groundY + grassH / 2f, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-sideAng), Mat4Transform.rotateAroundX(90)),
            sideLen, grassH
        );

        // Trees behind statue
        backTree1 =  makePlane(gl, "backTree1", "back_tree1", 
            winCenterX, groundY + 25f/2, frontZ - 45f, 
            Mat4Transform.rotateAroundX(90), 60f, 25f
        );

        backTree2 =  makePlane(gl, "backTree2", "back_tree2", 
            winCenterX, groundY + 25f/2, frontZ - 35f, 
            Mat4Transform.rotateAroundX(90), 50f, 25f
        );

        // Butterflies animation
        Vec3 statueCentre = new Vec3(statueX, 0f, statueZ);
        butterflies = new Butterfly[5];
        for (int i = 0; i < butterflies.length; i++) {
            butterflies[i] = new Butterfly(gl, light, camera, textures, shader, "butterfly",
                statueCentre, 4f + i, 8f + i * 1.5f);
        }
    }

    // method to make a textured plane given coords
    private Model makePlane(GL3 gl, String name, String texName, float cx, float cy, float cz, Mat4 rot, float a, float b) {
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(cx, cy, cz),
            Mat4.multiply(rot, Mat4Transform.scale(a*1.01f, 1f, b*1.01f)));

        Mesh mesh = new Mesh(gl, Plane.vertices.clone(), Plane.indices.clone());
        Material material = new Material(
            new Vec3(1f, 1f, 1f), new Vec3(1f, 1f, 1f), new Vec3(0f, 0f, 0f), 1f);
        material.setDiffuseMap(textures.get(texName));
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    private Model makeWindowFrame(GL3 gl, float cx, float cy, float cz, float w, float h) {
        Mat4 m = Mat4.multiply(
            Mat4Transform.translate(cx, cy, cz),
            Mat4.multiply(Mat4Transform.rotateAroundX(90), Mat4Transform.scale(w, 1f, h)));

        Mesh mesh = new Mesh(gl, Plane.vertices.clone(), Plane.indices.clone());
        Shader frameShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_window.txt");
        Material material = new Material(
            new Vec3(1f, 1f, 1f), new Vec3(1f, 1f, 1f), new Vec3(0.3f, 0.3f, 0.3f), 0.0f);
        material.setDiffuseMap(textures.get("window"));
        return new Model("windowFrame", mesh, m, frameShader, material, new Renderer(), light, camera);
    }

    public void update(double time) {
        for (Butterfly b : butterflies) b.update(time);
    }

    public void render(GL3 gl) {
        back.render(gl);
        left.render(gl);
        right.render(gl);
        top.render(gl);
        bottom.render(gl);
        windowFrame.render(gl);
        statue.render(gl);
        frontGrass1.render(gl);
        frontGrass2.render(gl);
        frontGrass3.render(gl);
        backTree1.render(gl);
        backTree2.render(gl);
        for (Butterfly b : butterflies) b.render(gl);
    }
}
