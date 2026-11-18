package objects;

import model.*;

import com.jogamp.opengl.GL3;

import gmaths.Mat4;
import gmaths.Mat4Transform;
import input.*;

/**
 * 
 * An abstract class for objects in the scene. This provides helper functions 
 * for creating cubes, spheres and planes. 
 * 
 * @author Emily Huang emilyjiahuang@gmail.com
 * @version 1.0 (17/11/2026)
 */

public abstract class SceneObject {
    
    protected Light light; 
    protected Camera camera;
    protected TextureLibrary textures; 

    protected SceneObject(Light light, Camera camera, TextureLibrary textures) {
        this.light = light; 
        this.camera = camera; 
        this.textures = textures;
    }

    // protected Model makeCube(GL3 gl, String name, Mat4 m, Shader shader, Material material) {

    // }
    // protected Model makeSphere(GL3 gl, String name, Mat4 m, Shader shader, Material material) {

    // }

    // helper method to create a plane
    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, Material material) {
        Mesh mesh = new Mesh(gl, Plane.vertices, Plane.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    // helper method to first scale, then rotate, then translate an object
    protected Mat4 placeObject(Mat4 parent, Mat4 rotation, float tx, float ty, float tz, float sx, float sy, float sz) {
        return Mat4.multiply(
            parent,
            Mat4.multiply(
                Mat4Transform.translate(tx, ty, tz),
                Mat4.multiply(
                    rotation, 
                    Mat4Transform.scale(sx, sy, sz)
                )
            )
        );
    }

    public abstract void render(GL3 gl);
}
