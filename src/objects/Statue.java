package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;

/**
 * 
 * Statue for area 3:
 * 
 * Made up of an oval body, a cartoon face, a spotlight on its head
 */

public class Statue extends SceneObject{

    // Body:
    private static final float BODY_W = 8f;
    private static final float BODY_H = 18f;
    private static final float BODY_D = 8f;
    private static final float CUTOFF = 1f; // so it is kind of in the floor here

    // Spotlight: made up of a stalk and a bulb like in the reference image.
    private static final float STALK_W = 0.2f;
    private static final float STALK_H = 2f;
    private static final float LAMP_SINK = 0.5f;
    private static final float BULB_W = 0.6f;
    private static final float BULB_H = 0.6f;
    private static final float BULB_D = 1.6f;
    private boolean spotOn = true;

    // Statue and spotlight animation: 
    private static final float SQUASH_AMOUNT = 0.05f;
    private static final float SQUASH_SPEED = 2f;
    private static final float SWEEP_ANGLE = 60f;
    private static final float SWEEP_SPEED = 0.8f;
    private static final float BULB_TILT = 65f; 

    private SGNode root;
    private SGTransformNode squash, lampMount, bulbDirection;

    private Model body;
    private Material normalFace, nearFace;
    private boolean robotNear = false;
    private Shader bulbShader;

    private Vec3 position;
    private Light spot;



    public Statue(GL3 gl, Light light, Camera camera, TextureLibrary textures, Vec3 position) {
        super(light, camera, textures);
        this.position = position;

        bulbShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_bulb.txt");
        Shader texShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_window.txt");
        Shader plainShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_cube_01.txt");

        // Body with two faces: default and a different face when the robot is near
        body = makeSphere(
            gl, "statueBody", 
            new Mat4(1), 
            texShader, MaterialConstants.plainDull, "temp"
        );
        normalFace = body.getMaterial();

        nearFace = new Material(new Vec3(1,1,1), new Vec3(1,1,1), new Vec3(0.2f,0.2f,0.2f), 32f);
        nearFace.setDiffuseMap(textures.get("temp"));

        // Stalk and bulb:
        Vec3 stalkCol = new Vec3(0.1f, 0.1f, 0.1f);
        Material stalkMat = new Material(
            stalkCol, stalkCol, new Vec3(0.3f, 0.3f, 0.3f), 32f
        );
        Model stalk = new Model(
            "stalk", 
            new Mesh(gl, Sphere.vertices, Sphere.indices),
            new Mat4(1), 
            plainShader, 
            stalkMat, 
            new Renderer(), 
            light, 
            camera
        );

        Vec3 bulbCol = new Vec3(0.1f, 0.1f, 0.1f);
        Material bulbMat = new Material(
            bulbCol, bulbCol, new Vec3(1f, 1f, 1f), 32f);
        Model bulb = new Model(
            "bulb", 
            new Mesh(gl, Sphere.vertices, Sphere.indices),
            new Mat4(1), 
            bulbShader, 
            bulbMat, 
            new Renderer(), 
            light, 
            camera
        );

        // Nodes:
        root = new SGNameNode("statue");
        SGTransformNode place = new SGTransformNode(
            "place", Mat4Transform.translate(position)
        );

        squash = new SGTransformNode("squash", new Mat4(1));
        
        SGTransformNode bodyShape = new SGTransformNode("bodyShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, BODY_H / 2f - CUTOFF, 0f),
                Mat4.multiply(
                    Mat4Transform.rotateAroundY(180), 
                    Mat4Transform.scale(BODY_W, BODY_H, BODY_D)
                )
            )
        );

        lampMount = new SGTransformNode("lampMount",
            Mat4Transform.translate(0f, BODY_H - CUTOFF - LAMP_SINK, 0f));
        SGTransformNode stalkShape = new SGTransformNode(
            "stalkShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, STALK_H / 2f, 0f), 
                Mat4Transform.scale(STALK_W, STALK_H, STALK_W)
            )
        );

        SGTransformNode bulbMount = new SGTransformNode(
            "bulbMount",
            Mat4Transform.translate(0f, STALK_H, 0f)
        );
        bulbDirection = new SGTransformNode(
            "bulbDirection", new Mat4(1)
        );
        SGTransformNode bulbShape = new SGTransformNode(
            "bulbShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, 0f, BULB_D * 0.3f), 
                Mat4Transform.scale(BULB_W, BULB_H, BULB_D)
            )
        );

        // hierarchy
        root.addChild(place);
            place.addChild(squash);
                squash.addChild(bodyShape);
                    bodyShape.addChild(new SGModelNode("body", body));
            place.addChild(lampMount);
                lampMount.addChild(stalkShape);
                    stalkShape.addChild(new SGModelNode("stalk", stalk));
                lampMount.addChild(bulbMount);
                    bulbMount.addChild(bulbDirection);
                    bulbDirection.addChild(bulbShape);
                        bulbShape.addChild(new SGModelNode("bulb", bulb));

        root.update();
    }

    public void update(double time) {
        float t = (float) time;

        // Squash and stretch: taller and thinner, then shorter and wider.
        // x and z use 1/sqrt(sy) so the statue keeps roughly the same volume.
        float sy  = 1f + SQUASH_AMOUNT * (float) Math.sin(t * SQUASH_SPEED);
        float sxz = 1f / (float) Math.sqrt(sy);
        squash.setTransform(Mat4Transform.scale(sxz, sy, sxz));

        // Keep the lamp on top of the body as it squashes
        lampMount.setTransform(Mat4Transform.translate(0f, (BODY_H - CUTOFF) * sy - LAMP_SINK, 0f));

        // Bulb: tilted down at the floor, sweeping side to side
        float sweep = SWEEP_ANGLE * (float) Math.sin(t * SWEEP_SPEED);
        bulbDirection.setTransform(Mat4.multiply(
            Mat4Transform.rotateAroundY(sweep),
            Mat4Transform.rotateAroundX(BULB_TILT)));

        // Update the spotlight position and direction to match the bulb
        if (spot != null) {
            if (MyKeyboardInput.spotOn) {
                spot.setBrightness(0.6f);
                if (MyKeyboardInput.dim) {
                    spot.setBrightness(0.2f);
                }
            } else {
                spot.setBrightness(0f);
            }
            float bulbY = (BODY_H - CUTOFF) * sy - LAMP_SINK + STALK_H;
            spot.setPosition(new Vec3(position.x, position.y + bulbY, position.z));

            Mat4 aim = Mat4.multiply(
                Mat4Transform.rotateAroundY(sweep),
                Mat4Transform.rotateAroundX(BULB_TILT));
            spot.setDirection(Mat4.multiply(aim, new Vec3(0f, 0f, 1f)));
        }

        root.update();
    }
    
    public void setRobotNear(boolean near) {
        if (near != robotNear) {
            robotNear = near;
            body.setMaterial(near ? nearFace : normalFace);
        }
    }

    public void render(GL3 gl) {
        bulbShader.use(gl);
        float glow = 0f;
        if (MyKeyboardInput.spotOn && spot != null) {
            glow = spot.getBrightness();
        }
        bulbShader.setFloat(gl, "glow", glow);
        root.draw(gl);
    }

    public void setSpotLight(Light spot) {
        this.spot = spot;
    }

    public void toggleSpot() {
        spotOn = !spotOn;
    }

    public void setSpotOn(boolean on) {
        spotOn = on;
    }

    public boolean isSpotOn() {
        return spotOn;
    }
}
