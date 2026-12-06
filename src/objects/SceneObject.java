package objects;

import model.*;

import com.jogamp.opengl.GL3;

import gmaths.Mat4;
import gmaths.Mat4Transform;
import gmaths.Vec3;
import input.*;

/**
 * 
 * An abstract class for objects in the scene. 
 * Provides helper methods to create cubes, planes and spheres. 
 * 
 * @author Emily Huang 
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

    // Cubes:
    protected Model makeCube(GL3 gl, String name, Mat4 m, Shader shader, Material material) {
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makeCube(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        return makeCube(gl, name, m, shader, textured);
    }

    // Planes:
    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, Material material) {
        Mesh mesh = new Mesh(gl, Plane.vertices, Plane.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        return makePlane(gl, name, m, shader, textured);
    }

    // Spheres:
    protected Model makeSphere(GL3 gl, String name, Mat4 m, Shader shader, Material material) {
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makeSphere(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        return makeSphere(gl, name, m, shader, textured);
    }

    protected Model makeTexturedCube(GL3 gl, String name, Mat4 m, Shader shader, String texName) {
        Material material = new Material(
            new Vec3(1f, 1f, 1f), 
            new Vec3(1f, 1f, 1f), 
            new Vec3(0.2f, 0.2f, 0.2f), 
            32f
        );
        material.setDiffuseMap(textures.get(texName));
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera );
    }

    protected Model makePlainCube(GL3 gl, String name, Mat4 m, Vec3 colour, Shader shader) {
        Mesh mesh = new Mesh(gl, Cube.vertices, Cube.indices);
        Material material = new Material(colour, colour, new Vec3(0.2f, 0.2f, 0.2f), 32f);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, String texName, Material material) {
        material.setDiffuseMap(textures.get(texName));
        Mesh mesh = new Mesh(gl, Plane.vertices, Plane.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    // helper method to create a textured sphere
    protected Model makeTexturedSphere(GL3 gl, String name, Mat4 m, Shader shader, String diffuseName) {
        Material material = new Material(
            new Vec3(1f, 1f, 1f),
            new Vec3(1f, 1f, 1f),
            new Vec3(0.2f, 0.2f, 0.2f),
            32f
        );
        material.setDiffuseMap(textures.get(diffuseName));
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makeTexturedSphere(GL3 gl, String name, Mat4 m, Shader shader, String diffuseName, Material material) {
        material.setDiffuseMap(textures.get(diffuseName));
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    // helper method to make a plain sphere
    protected Model makePlainSphere(GL3 gl, String name, Mat4 m, Vec3 colour, Shader shader) {
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
        Material material = new Material(colour, colour, new Vec3(0.2f, 0.2f, 0.2f), 32f);
        return new Model(name, mesh, m, shader, material, new Renderer(), light, camera);
    }

    protected Model makePlainSphere(GL3 gl, String name, Mat4 m, Material material, Shader shader) {
        Mesh mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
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

    protected Mat4 placeObject(Mat4 parent, float tx, float ty, float tz, float sx, float sy, float sz) {
        return placeObject(parent, new Mat4(1), tx, ty, tz, sx, sy, sz);
    }

    public abstract void render(GL3 gl);
}
