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

    private Model back, left, right, top, bottom, statue, frontGrass1, 
        frontGrass2, frontGrass3, backTree1, backTree2, backGrass1, backGrass2, 
        backGrass3, bushes, backTree1L, backTree1R, vine;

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
        
        // Statue
        float statueH = 14f;                  
        float statueW = 10f;                     
        float statueX = winCenterX;      
        float statueZ = frontZ -10f;            
        statue = makePlane(gl, "outStatue", "statue",
            statueX, groundY + statueH / 2f + 2f, statueZ,
            Mat4Transform.rotateAroundX(90), statueW, statueH);

        // Grass
        float grassH = 6f;
        float grassW = 25f;
        float grassX = winCenterX;
        float grassZ = frontZ - 3.5f; 

        float edgeX   = grassW / 2f;              
        float sideDX  = boxW / 2f - edgeX;         
        float sideDZ  = frontZ - grassZ;             
        float sideLen = (float) Math.sqrt(sideDX * sideDX + sideDZ * sideDZ);
        float sideAng = (float) Math.toDegrees(Math.atan2(sideDZ, sideDX));

        float sideCX = edgeX + sideDX / 2f;          
        float sideCZ = (grassZ + frontZ) / 2f;
       
        frontGrass1 = makePlane(
            gl, "frontGrass1", "front_grass", 
            grassX, groundY + grassH / 2f, grassZ, 
            Mat4Transform.rotateAroundX(90), grassW, grassH
        );
        frontGrass2 = makePlane(
            gl, "frontGrass2", "front_grass", 
            winCenterX - sideCX, groundY + grassH / 2f, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(sideAng), Mat4Transform.rotateAroundX(90)),
            sideLen, grassH
        );
        frontGrass3 = makePlane(
            gl, "frontGrass3", "front_grass", 
            winCenterX + sideCX, groundY + grassH / 2f, sideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-sideAng), Mat4Transform.rotateAroundX(90)),
            sideLen, grassH
        );

        float lightH = 7f;
        float lightW = grassW;
        float lightZ = frontZ - 6.5f;

        float lightEdgeX  = lightW / 2f;
        float lightSideDX = boxW / 2f - lightEdgeX;   
        float lightSideDZ = frontZ - lightZ;       
        float lightSideLen = (float) Math.sqrt(lightSideDX * lightSideDX + lightSideDZ * lightSideDZ);
        float lightSideAng = (float) Math.toDegrees(Math.atan2(lightSideDZ, lightSideDX));

        float lightSideCX = lightEdgeX + lightSideDX / 2f;
        float lightSideCZ = (lightZ + frontZ) / 2f;

        backGrass1 = makePlane(gl, "lightGrass1", "back_grass",
            grassX, groundY + lightH / 2f, lightZ,
            Mat4Transform.rotateAroundX(90), lightW, lightH
        );
        backGrass2 = makePlane(gl, "lightGrass2", "back_grass",
            winCenterX - lightSideCX, groundY + lightH / 2f, lightSideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(lightSideAng), Mat4Transform.rotateAroundX(90)),
            lightSideLen, lightH
        );
        backGrass3 = makePlane(gl, "lightGrass3", "back_grass",
            winCenterX + lightSideCX, groundY + lightH / 2f, lightSideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-lightSideAng), Mat4Transform.rotateAroundX(90)),
            lightSideLen, lightH
        );

        float tree1H = 25f;
        float tree1W = 60f;
        float tree1Z = frontZ - 35f;

        float tree1EdgeX  = tree1W / 2f;                   // where the middle piece ends
        float tree1SideDX = boxW / 2f - tree1EdgeX;        // sideways distance from there to the side wall
        float tree1SideDZ = frontZ - tree1Z;               // forward distance to the window wall
        float tree1SideLen = (float) Math.sqrt(tree1SideDX * tree1SideDX + tree1SideDZ * tree1SideDZ);
        float tree1SideAng = (float) Math.toDegrees(Math.atan2(tree1SideDZ, tree1SideDX));

        float tree1SideCX = tree1EdgeX + tree1SideDX / 2f;
        float tree1SideCZ = (tree1Z + frontZ) / 2f;

        backTree1 = makePlane(gl, "backTree1", "back_tree1",
            winCenterX, groundY + tree1H / 2f, tree1Z,
            Mat4Transform.rotateAroundX(90), tree1W, tree1H
        );
        backTree1L = makePlane(gl, "backTree1L", "back_tree1",
            winCenterX - tree1SideCX, groundY + tree1H / 2f, tree1SideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(tree1SideAng), Mat4Transform.rotateAroundX(90)),
            tree1SideLen, tree1H
        );
        backTree1R = makePlane(gl, "backTree1R", "back_tree1",
            winCenterX + tree1SideCX, groundY + tree1H / 2f, tree1SideCZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-tree1SideAng), Mat4Transform.rotateAroundX(90)),
            tree1SideLen, tree1H
        );

        backTree2 =  makePlane(gl, "backTree2", "back_tree2", 
            winCenterX, groundY + 25f/2 - 3f, frontZ - 25f, 
            Mat4Transform.rotateAroundX(90), 50f, 25f
        );

        float bushH = 10f;
        float bushW = bushH * 3f; 
        bushes = makePlane(
            gl, "bushes", "bushes",
            winCenterX, groundY + bushH / 2f, frontZ - 16.5f,
            Mat4Transform.rotateAroundX(90), bushW, bushH
        );

        // Butterflies animation
        Vec3 statueCentre = new Vec3(statueX, 0f, statueZ);
        butterflies = new Butterfly[5];
        for (int i = 0; i < butterflies.length; i++) {
            butterflies[i] = new Butterfly(gl, light, camera, textures, shader, "butterfly",
                statueCentre, 4f + i, 8f + i * 1.5f);
        }

        float vineH = 14f;
        float vineW = 22f;                
        vine = makePlane(gl, "outVines", "out_vines",
            grassX, topY - vineH / 2f - 2f, grassZ,
            Mat4Transform.rotateAroundX(90), vineW, vineH
        );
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

    public void update(double time) {
        for (Butterfly b : butterflies) b.update(time);
    }

    public void render(GL3 gl) {
        back.render(gl);
        left.render(gl);
        right.render(gl);
        top.render(gl);
        bottom.render(gl);
        statue.render(gl);
        frontGrass1.render(gl);
        frontGrass2.render(gl);
        frontGrass3.render(gl);
        backTree1.render(gl);
        backTree1L.render(gl);
        backTree1R.render(gl);
        backTree2.render(gl);
        backGrass1.render(gl);
        backGrass2.render(gl);
        backGrass3.render(gl);
        bushes.render(gl);
        vine.render(gl);
        for (Butterfly b : butterflies) b.render(gl);
    }
}
