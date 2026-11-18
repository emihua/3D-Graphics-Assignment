package objects;

import gmaths.*;
import input.Camera;
import model.*;
import com.jogamp.opengl.*;
/**
 * 
 * Outside scene from the window. 
 * Made up of 5 planes to act as a skybox. 
 * It is a natural scene of some trees flowing in the wind. 
 */

public final class Outside {

    private static final float WIDTH_SCALE = 4f;    // box width = window width * this
    private static final float DEPTH_SCALE = 3f;    // box depth = window width * this
    private static final float HEIGHT_ABOVE = 0.1f; // extra height above the window, as a fraction of window height

    private Light light;
    private Camera camera;
    private TextureLibrary textures;
    private Shader shader;

    private Model back, left, right, top, bottom, windowFrame;

    public Outside(
        GL3 gl, Light light, Camera camera, TextureLibrary textures, float winCenterX, float winBottom, float winWidth, float winHeight, float frontZ) {

        this.light = light;
        this.camera = camera;
        this.textures = textures;
        this.shader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_outside.txt");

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

        back = makePlane(gl, "outBack", "out_back",
            winCenterX, midY, backZ, Mat4Transform.rotateAroundX(90), boxW, boxH);
        left = makePlane(gl, "outLeft", "out_left",
            leftX, midY, midZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(90), Mat4Transform.rotateAroundX(90)),
            boxD, boxH
        );
        right = makePlane(gl, "outRight", "out_right",
            rightX, midY, midZ,
            Mat4.multiply(Mat4Transform.rotateAroundY(-90), Mat4Transform.rotateAroundX(90)),
            boxD, boxH
        );
        top = makePlane(gl, "outTop", "out_sky",
            winCenterX, topY, midZ, Mat4Transform.rotateAroundX(180), boxW, boxD);
        bottom = makePlane(gl, "outGround", "out_floor",
            winCenterX, groundY, midZ, Mat4Transform.rotateAroundX(0), boxW, boxD);

        windowFrame = makeWindowFrame(gl, winCenterX, winCenterY, frontZ + 0.3f, winWidth, winHeight);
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


    public void render(GL3 gl) {
        back.render(gl);
        left.render(gl);
        right.render(gl);
        top.render(gl);
        bottom.render(gl);
        windowFrame.render(gl);
    }
}
