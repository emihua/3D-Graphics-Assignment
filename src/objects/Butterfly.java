package objects;

import gmaths.*;
import input.*;
import model.*;
import com.jogamp.opengl.*;

/**
 * 
 * Butterfly scene graph to be used in the outside scene. 
 * Each butterfy is made of 2 planes. 
 * They fly in different sized circles around the statue at varying speeds, 
 * height and direction. 
 * 
 * @author Emily Huang
 * @version 1.0 (20.11.26)
 */
public final class Butterfly extends SceneObject {
    
    private static final float WING_W = 0.5f;
    private static final float WING_H = 1f;

    private SGNode butterfly;
    private SGTransformNode flight, leftHinge, rightHinge; 

    private Vec3 centre; // where the butterfly is circling     
    private float pathRadius;      
    private float pathHeight;       
    private float flightSpeed;       
    private float offset;
    private float direction; 

    public Butterfly(GL3 gl, Light light, Camera camera, TextureLibrary textures, Shader shader, String texName, Vec3 centre, float pathRadius, float pathHeight) {
        
        super(light, camera, textures);

        this.centre = centre;
        this.pathRadius = pathRadius;
        this.pathHeight = pathHeight;
        this.flightSpeed = 0.3f + (float) (Math.random() * 0.4);
        this.offset = (float) (Math.random() * 7);
        if (Math.random() > 0.5f) {
            this.direction = 1f;
        } else {
            this.direction = -1f;
        }

        Material mat = new Material(
            new Vec3(1,1,1), 
            new Vec3(1,1,1), 
            new Vec3(0,0,0), 
            1f
        );
        mat.setDiffuseMap(textures.get("butterfly"));

        Model leftWing = makePlane(
            gl, "leftWing",  new Mat4(1), shader, mat
        );
        Model rightWing = makePlane(
            gl, "rightWing", new Mat4(1), shader, mat
        );

        Mat4 leftPlace = Mat4.multiply(
            Mat4Transform.translate(-WING_W / 2f, 0, 0),
            Mat4Transform.scale(WING_W, 1f, WING_H)
        );
        Mat4 rightPlace = Mat4.multiply(
            Mat4Transform.translate(WING_W / 2f, 0, 0),
            Mat4Transform.scale(-WING_W, 1f, WING_H)
        );

                            
        butterfly = new SGNameNode("butterfly");
        flight = new SGTransformNode("flight", new Mat4(1));
        leftHinge  = new SGTransformNode("leftHinge", new Mat4(1));
        rightHinge = new SGTransformNode("rightHinge", new Mat4(1));

        SGTransformNode leftWingPlace  = new SGTransformNode("leftWingPlace", leftPlace);
        SGTransformNode rightWingPlace = new SGTransformNode("rightWingPlace", rightPlace);

        butterfly.addChild(flight);
        flight.addChild(leftHinge);
        leftHinge.addChild(leftWingPlace);
        leftWingPlace.addChild(new SGModelNode("leftWingShape", leftWing));
        flight.addChild(rightHinge);
        rightHinge.addChild(rightWingPlace);
        rightWingPlace.addChild(new SGModelNode("rightWingShape", rightWing));

        butterfly.update();
    }

    public void update(double time) {
        float t = (float) time;

        // go around in a circle, with varying height
        float a = direction * t * flightSpeed + offset;
        float r = pathRadius + 0.5f * (float) Math.sin(t * 0.2f + offset);
        float x = centre.x + r * (float) Math.cos(a);
        float z = centre.z + r * (float) Math.sin(a);
        float y = pathHeight + 0.6f * (float) Math.sin(t * 3f + offset);
        
        // face right way
        float yaw = (float) -Math.toDegrees(a);
        if (direction == -1f) {
            yaw = yaw + 180f;
        }
        

        Mat4 f = Mat4Transform.translate(x, y, z);
        f = Mat4.multiply(f, Mat4Transform.rotateAroundY(yaw));
        flight.setTransform(f);

        // flap wings
        float flap = 30f + 40f * (float) Math.sin(t * 14f + offset);
        leftHinge.setTransform(Mat4Transform.rotateAroundZ(-flap));   // negative lifts the left wing
        rightHinge.setTransform(Mat4Transform.rotateAroundZ(flap));

        butterfly.update();
    }

    public void render(GL3 gl) {
        butterfly.draw(gl);
    }
}
