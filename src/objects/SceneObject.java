package objects;

import model.*;

import com.jogamp.opengl.GL3;

import gmaths.Mat4;
import input.*;

/**
 * 
 * An abstract class for creating models to make it easier and take less lines.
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

    protected Model makeCube(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName, String specName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        textured.setSpecularMap(textures.get(specName));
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

    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName, String specName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        textured.setSpecularMap(textures.get(specName));
        return makePlane(gl, name, m, shader, textured);
    }

    protected Model makePlane(GL3 gl, String name, Mat4 m, Shader shader, Material material, String texName, String specName, String emiName) {
        Material textured = material.clone();
        textured.setDiffuseMap(textures.get(texName));
        textured.setSpecularMap(textures.get(specName));
        textured.setEmissionMap(textures.get(emiName));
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

    public abstract void render(GL3 gl);
}
