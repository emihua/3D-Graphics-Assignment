package model;
import objects.Sphere;
import input.*;

import gmaths.*;
import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;

/**
 * The majority of the contents of this class are directly from the lab materials provided by Dr Steve Maddock. 
 * Code that I have added has been labelled. This was to help create a spotlight in area three.
 */
  
public class Light {
  
  private Material material;
  private Vec3 position;
  private Mat4 modelMatrix;
  private Shader shader;
  private Camera camera;
  private Mesh mesh;

  // Added by Emily Huang:
  private Vec3 direction = new Vec3(0f, -1f, 0f);
  private float innerAngle = 12f;
  private float outerAngle = 18f;
  private float brightness = 1f;
 
  public void setDirection(Vec3 d) { direction = d; }
  public Vec3 getDirection() { return direction; }
  public void setConeAngles(float inner, float outer) {
    innerAngle = inner;
    outerAngle = outer;
  }
  public float getCutOff() { return (float) Math.cos(Math.toRadians(innerAngle)); }
  public float getOuterCutOff() { return (float) Math.cos(Math.toRadians(outerAngle)); }
  public void setBrightness(float b) { brightness = Math.max(0f, Math.min(1f, b)); }
  public float getBrightness() { return brightness; }
  // End of the additonal code by Emily Huang
    
  public Light(GL3 gl, Camera camera) {
    this(gl, MaterialConstants.dullWhiteLightSource, new Vec3(3f,2f,1f), camera);
  }

  public Light(GL3 gl, Material material, Vec3 position, Camera camera) {
    this.material = material;
    this.position = position;
    this.camera = camera;
    modelMatrix = new Mat4(1);
    modelMatrix = Mat4.multiply(Mat4Transform.scale(0.3f,0.3f,0.3f), modelMatrix);
    shader = new Shader(gl, "assets/shaders/vs_light_01.txt", "assets/shaders/fs_light_01.txt");
    mesh = new Mesh(gl, Sphere.vertices, Sphere.indices);
  }
  
  public void setPosition(Vec3 v) {
    position.x = v.x;
    position.y = v.y;
    position.z = v.z;
  }
  
  public void setPosition(float x, float y, float z) {
    position.x = x;
    position.y = y;
    position.z = z;
  }
  
  public Vec3 getPosition() {
    return position;
  }
  
  public void setMaterial(Material m) {
    material = m;
  }
  
  public Material getMaterial() {
    return material;
  }
  
  public void setCamera(Camera camera) {
    this.camera = camera;
  }
  
  public void render(GL3 gl) { 
    //System.out.println("Light.render");

    // Use modelMatrix which is scaled to required size already. 
    // Need to translate this to correct position.
    // As it is only a visual indicator of the light position,
    // there is no need for any orientation settings.
    // If required, e.g. for a directional shape, could change this.
    Mat4 localMM = Mat4.multiply(Mat4Transform.translate(position), modelMatrix);
    Mat4 mvpMatrix = Mat4.multiply(camera.getPerspectiveMatrix(), 
                                   Mat4.multiply(camera.getViewMatrix(),
                                   localMM));
    shader.use(gl);
    shader.setVec3(gl, "colour", material.getDiffuse());
    shader.setFloatArray(gl, "mvpMatrix", mvpMatrix.toFloatArrayForGLSL());
    
    mesh.render(gl);
  }

}