package objects;

import model.*;
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;

/**
 * Robot scene graph
 * 
 * Robot is made entirely of spheres. This includes a body, head, tail, eyes, antenna, ears and a visor for the eyes. 
 * The robot (Robbie) performs the following movements:
 * - Idle: sleeping
 * - A: Robbie wakes up when user presses the 'O' key, his eyes and antenna light up.
 * - B: Robbie rolls towards the phone, pauses and looks at the screen.
 * - C: Robbie rolls towards the window in area 2, looks out the window and admires the view. 
 * - D: Robbie rolls towards area 3
 * - E: Robbie interacts with the statue, the statue reacts to Robbie and he becomes scared 
 * - F: Robbie quickly rolls to the back of area 3, then reappears back in area 1 with idle state.
 * Animations are done by changing Euler angles on the scene graph transform nodes. 
 * 
 * @author Emily Huang
 */
public final class Robot extends SceneObject {

    // Robot parts:
    private static final float TAIL_R   = 0.33f; 
    private static final float NECK_Y   = 1.35f;
    private static final float EYE_X    = 0.65f;
    private static final float EYE_Y    = 0.05f;
    private static final float EYE_Z    = 1.21f; 

    // Route from A to F:
    private static final float START_X          = -33f;
    private static final float START_Z          = 8f;
    private static final float START_HEADING    = 90f;
    private static final float B_STOP_X         = -25f; // in front of phone
    private static final float B_STOP_Z         = 0f; 
    private static final float C_STOP_X         = 0f; // in front of window
    private static final float C_STOP_Z         = -8f;
    private static final float D_STOP_X         = 12.5f; // between area 2 and 3
    private static final float D_STOP_Z         = 0f;
    private static final float E_STOP_X         = 25f; // in front of statue
    private static final float E_STOP_Z         = -1f;
    private static final float F_STOP_X         = 28f; // back of area 3
    private static final float F_STOP_Z         = 10f;
    private static final float STATUE_X         = 25f;
    private static final float STATUE_Z         = -7.8f;
    private static final float FACE_BACK        = 180f;

    // Breathe and sleep animation 
    private static final float BREATH_SPEED     = 1.6f;
    private static final float BREATH_WIDEN     = 0.04f;
    private static final float BREATH_RISE      = 0.025f;
    private static final float SLEEP_HEAD_SIDE  = 20f;
    private static final float SLEEP_HEAD_FWD   = 8f;

    // Scene graph
    private SGNode root;
    private SGTransformNode move, tailSpin, lean, breathe, neck, headTilt;
    private SGTransformNode[] eyes = new SGTransformNode[2];   // [0] = left, [1] = right
    private SGTransformNode[] ears = new SGTransformNode[2];
    private Model eye, sprout;

    // Poses
    private float posX          = START_X;
    private float posZ          = START_Z;
    private float heading       = START_HEADING; 
    private float tailRoll      = 0f;
    private float leanForward   = 0f;
    private float leanSide      = 0f;
    private float headForward   = 0f;
    private float headSide      = 0f;
    private float headTurn      = 0f;
    private float eyeOffsetX    = 0f;
    private float eyeOpen       = 1f;
    private float earDroop      = 160f;
    private float earSwing      = 0f;
    private float breathXZ      = 1f;
    private float breathY       = 1f;
    private float lastX         = START_X;
    private float lastZ         = START_Z; 

    // Animation states
    private boolean awake       = false;
    private int stage           = 0;
    private double stageStart   = 0;
    private double lastTime     = 0;

    public Robot(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures);

        Shader texShader   = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_plane.txt");
        Shader plainShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_robot.txt");

        Model body  = makeSphere(gl, "robotBody", new Mat4(1), texShader, MaterialConstants.robotMetal, "robot_body");
        Model head  = makeSphere(gl, "robotHead", new Mat4(1), texShader, MaterialConstants.robotMetal, "robot_head");
        Model tail  = makeSphere(gl, "robotTail", new Mat4(1), texShader, MaterialConstants.robotMetal, "robot_tail");
        Model visor = makeSphere(gl, "robotVisor", new Mat4(1), plainShader, MaterialConstants.robotVisor);
        Model ear   = makeSphere(gl, "robotEar", new Mat4(1), plainShader, MaterialConstants.robotMetal);
        Model stalk = makeSphere(gl, "robotStalk", new Mat4(1), plainShader, MaterialConstants.robotMetal);
        sprout      = makeSphere(gl, "robotSprout", new Mat4(1), plainShader, MaterialConstants.antennaOff);
        eye         = makeSphere(gl, "robotEye", new Mat4(1), plainShader, MaterialConstants.robotEyeOff);

        float bodyH     = 3.6f;
        float headW     = 3.2f;
        float headH     = 2.5f;
        float headD     = 2.5f;
        float stalkH    = 0.27f;

        root = new SGNameNode("robot");
        move = new SGTransformNode("move", new Mat4(1));

        SGTransformNode tailPlace = new SGTransformNode(
            "tailPlace", 
            Mat4Transform.translate(0f, TAIL_R, 0f)
        );
        tailSpin = new SGTransformNode("tailSpin", new Mat4(1));
        SGTransformNode tailShape = new SGTransformNode(
            "tailShape", 
            Mat4Transform.scale(TAIL_R * 2f, TAIL_R * 2f, TAIL_R * 2f)
        );

        lean = new SGTransformNode("lean", new Mat4(1));
        SGTransformNode bodyPlace = new SGTransformNode(
            "bodyPlace", 
            Mat4Transform.translate(0f, TAIL_R * 0.2f + bodyH / 2f, 0f)
        );

        breathe = new SGTransformNode("breathe", new Mat4(1));
        SGTransformNode bodyShape = new SGTransformNode("bodyShape",
            Mat4.multiply(Mat4Transform.rotateAroundY(180), Mat4Transform.scale(3.5f, bodyH, 3.5f)));
        
        neck = new SGTransformNode("neck", Mat4Transform.translate(0f, NECK_Y, 0f));
        headTilt = new SGTransformNode("headTilt", new Mat4(1));
        SGTransformNode headPlace = new SGTransformNode(
            "headPlace", 
            Mat4Transform.translate(0f, headH / 2f * 0.75f, 0f)
        );
        SGTransformNode headShape = new SGTransformNode(
            "headShape",
            Mat4.multiply(
                Mat4Transform.rotateAroundY(180), 
                Mat4Transform.scale(headW, headH, headD)
        ));
        SGTransformNode visorShape = new SGTransformNode(
            "visorShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, 0f, headD * 0.3f),
                Mat4Transform.scale(headW * 0.75f, headH * 0.65f, headD * 0.5f)
        ));

        SGTransformNode antennaBase = new SGTransformNode(
            "antennaBase", 
            Mat4Transform.translate(0f, headH / 2f * 0.95f, 0f)
        );
        SGTransformNode stalkShape = new SGTransformNode(
            "stalkShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, stalkH / 2f, 0f), 
                Mat4Transform.scale(0.1f, stalkH, 0.1f)
        ));
        SGTransformNode sproutShape = new SGTransformNode(
            "sproutShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, stalkH, 0f), 
                Mat4Transform.scale(0.3f, 0.21f, 0.3f)
        ));

        root.addChild(move);
            move.addChild(tailPlace);
                tailPlace.addChild(tailSpin);
                    tailSpin.addChild(tailShape);
                        tailShape.addChild(new SGModelNode("tail", tail));
                tailPlace.addChild(lean);
                    lean.addChild(bodyPlace);
                        bodyPlace.addChild(breathe);
                            breathe.addChild(bodyShape);
                                bodyShape.addChild(new SGModelNode("body", body));
                        bodyPlace.addChild(neck);
                            neck.addChild(headTilt);
                                headTilt.addChild(headPlace);
                                    headPlace.addChild(headShape);
                                        headShape.addChild(new SGModelNode("head", head));
                                    headPlace.addChild(visorShape);
                                        visorShape.addChild(new SGModelNode("visor", visor));
                                    headPlace.addChild(antennaBase);
                                        antennaBase.addChild(stalkShape);
                                            stalkShape.addChild(new SGModelNode("stalk", stalk));
                                        antennaBase.addChild(sproutShape);
                                            sproutShape.addChild(new SGModelNode("sprout", sprout));
        // Eyes and ears
        for (int i = 0; i < 2; i++) {
            float side = (i == 0) ? -1f : 1f;

            eyes[i] = new SGTransformNode("eye" + i, new Mat4(1));
            SGTransformNode eyeShape = new SGTransformNode(
                "eyeShape" + i,
                Mat4.multiply(Mat4Transform.rotateAroundY(side * 18f), // to follow the visor curve
                    Mat4.multiply(
                        Mat4Transform.rotateAroundX(-4f), 
                        Mat4Transform.scale(0.6f, 0.77f, 0.15f))
            ));
            headPlace.addChild(eyes[i]);
                eyes[i].addChild(eyeShape);
                    eyeShape.addChild(new SGModelNode("eye" + i, eye));

            SGTransformNode earHinge = new SGTransformNode(
                "earHinge" + i,
                Mat4Transform.translate(side * headW / 2f * 0.8f, headH / 2f * 0.6f, 0f)
            );

            ears[i] = new SGTransformNode("ear" + i, new Mat4(1));
            SGTransformNode earShape = new SGTransformNode(
                "earShape" + i,
                Mat4.multiply(
                    Mat4Transform.translate(0f, 1.6f, 0f), 
                    Mat4Transform.scale(0.35f, 3.2f, 1.1f)
            ));

            headPlace.addChild(earHinge);
                earHinge.addChild(ears[i]);
                    ears[i].addChild(earShape);
                        earShape.addChild(new SGModelNode("ear" + i, ear));
        }
        applyPose();
    }

    private void applyPose() {
        move.setTransform(Mat4.multiply(Mat4Transform.translate(posX, 0f, posZ), Mat4Transform.rotateAroundY(heading)));
        tailSpin.setTransform(Mat4Transform.rotateAroundX(tailRoll));
        lean.setTransform(Mat4.multiply(Mat4Transform.rotateAroundX(leanForward), Mat4Transform.rotateAroundZ(-leanSide)));
        breathe.setTransform(Mat4Transform.scale(breathXZ, breathY, breathXZ));
        neck.setTransform(Mat4Transform.translate(0f, NECK_Y * breathY, 0f));

        float headXZ = 1f + (breathXZ - 1f) * 0.6f;
        float headY  = 1f + (breathY  - 1f) * 0.6f;
        headTilt.setTransform(
            Mat4.multiply(
                Mat4Transform.rotateAroundY(headTurn), 
                Mat4.multiply(
                    Mat4Transform.rotateAroundX(headForward), 
                    Mat4.multiply(
                        Mat4Transform.rotateAroundZ(-headSide), 
                        Mat4Transform.scale(headXZ, headY, headXZ)
        ))));
        
        float wide = 1f + Math.max(0f, eyeOpen - 1f) * 0.5f; 
        Mat4 eyeSquash = Mat4Transform.scale(wide, eyeOpen, 1f + Math.abs(eyeOffsetX) * 20f);
        for (int i = 0; i < 2; i++) {
            float side = (i == 0) ? -1f : 1f;
            eyes[i].setTransform(
                Mat4.multiply(
                    Mat4Transform.translate(side * EYE_X + eyeOffsetX, EYE_Y, EYE_Z), 
                    eyeSquash
            ));
            ears[i].setTransform(
                Mat4.multiply(
                    Mat4Transform.rotateAroundX(earSwing), 
                    Mat4Transform.rotateAroundZ(-side * earDroop)
            ));
        }
        root.update();
    }

    public void start() { // start animation
        if (!awake) {
            awake = true;
            stage = 0;
            stageStart = lastTime;
        }
    }

    public void reset() { // reset to sleeping position
        awake = false;
        stage = 0;
        posX = START_X;
        posZ = START_Z;
        heading = START_HEADING;
        leanForward = 0f;
        leanSide = 0f;
        eyeOffsetX = 0f;
        lastX = START_X; 
        lastZ = START_Z;
        applyPose();
    }

    private void nextStage(double time) { // change to following stage
        stage++;
        stageStart = time;
        if (stage > 5) {
            reset();
        }
    }

    public void update(double time) {
        if (MyKeyboardInput.robotPaused && awake) {
            stageStart += time - lastTime;
            lastTime = time;
            return;
        }
        lastTime = time;

        if (!awake) {
            sleeping(time);
        } else {
            float breath = (float) Math.sin(time * BREATH_SPEED);
            breathXZ = 1f + BREATH_WIDEN * 0.4f * breath;
            breathY  = 1f + BREATH_RISE * 0.4f * breath;

            double t = time - stageStart;
            switch (stage) {
                case 0: animateA(t, time); break;
                case 1: animateB(t, time); break;
                case 2: animateC(t, time); break;
                case 3: animateD(t, time); break;
                case 4: animateE(t, time); break;
                case 5: animateF(t, time); break;
            }
        }

        // tail roll
        float mx = posX - lastX;
        float mz = posZ - lastZ;
        tailRoll += (float) Math.toDegrees((float) Math.sqrt(mx * mx + mz * mz) / TAIL_R);
        lastX = posX;
        lastZ = posZ;

        applyPose();
    }

    private void sleeping(double time) { // idle sleeping animation
        float breath = (float) Math.sin(time * BREATH_SPEED);
        breathXZ = 1f + BREATH_WIDEN * breath;
        breathY  = 1f + BREATH_RISE * breath;
        headSide = SLEEP_HEAD_SIDE + 3f * breath;
        headForward = SLEEP_HEAD_FWD + 1.5f * breath;
        eyeOpen = 0.12f;
        earDroop = 160f;
        earSwing = 0f;
        leanForward = 0f;
        leanSide = 0f;
        eye.setMaterial(MaterialConstants.robotEyeOff);
        sprout.setMaterial(MaterialConstants.antennaOff);
    }

    // A: wakes up
    private void animateA(double t, double time) {
        // eyes open between 0.3 and 1.2 seconds
        float open = (float) ((t - 0.3) / 1.2);
        if (open < 0) open = 0;
        if (open > 1) open = 1;
        eyeOpen = 0.12f + 0.88f * open;   

        // lift head up (0 - 2s)
        float wake = Math.min(1f, (float) (t / 2.0));
        headSide = SLEEP_HEAD_SIDE * (1f - wake);
        headForward = SLEEP_HEAD_FWD  * (1f - wake);

        // 2 blinks
        if ((t > 2.0 && t < 2.15) || (t > 2.5 && t < 2.65)) {
            eyeOpen = 0.1f;
        }

        if (t < 0.5) { // eyes turn on
            eye.setMaterial(MaterialConstants.robotEyeOff); 
        } else if (t < 1.2) { 
            boolean flick = ((int) (t * 12)) % 3 != 0;
            eye.setMaterial(flick ? MaterialConstants.robotEyeDim : MaterialConstants.robotEyeOff);
        } else if (t < 1.8) { 
            eye.setMaterial(MaterialConstants.robotEyeDim); 
        } else { eye.setMaterial(MaterialConstants.robotEye); }

        // sprouts turns on
        boolean antennaLit = t > 3.1 || (t > 2.3 && t < 2.45) || (t > 2.65 && t < 2.8);
        sprout.setMaterial(antennaLit ? MaterialConstants.antennaOn : MaterialConstants.antennaOff);

        if (t > 4.0) nextStage(time);
    }

    // B: rolls to the phone and reads the message
    private void animateB(double t, double time) {
        float dx = B_STOP_X - START_X;
        float dz = B_STOP_Z - START_Z;
        float toPhone = (float) Math.toDegrees(Math.atan2(dx, dz));
        float leanMax = 10f;

        // face and roll to phone
        heading = START_HEADING + (toPhone - START_HEADING) * Math.min(1f, (float) (t / 0.3));
        float roll = Math.max(0f, Math.min(1f, (float) ((t - 0.3) / 2.0)));
        posX = START_X + dx * roll;
        posZ = START_Z + dz * roll;

        if (t < 2.0) { // lean forward while rolling
            float leanIn = Math.min(1f, (float) (t / 0.3));
            leanForward = leanMax * leanIn;
            earSwing = 5f * leanIn;
            headForward = 0f;
        } else { // brake
            float brake = Math.min(1f, (float) ((t - 2.0) / 1.2));
            float rock = (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            leanForward = leanMax * rock;
            earSwing = 10f * rock;
            headForward = -20f * Math.max(0f, Math.min(1f, (float) ((t - 2.6) / 0.6)));
        }

        // face phone
        if (t > 2.2) { heading = toPhone + (FACE_BACK - toPhone) * Math.min(1f, (float) ((t - 2.2) / 0.8)); }

        if (t > 3.4) { // squint and read message
            float squint = Math.min(1f, (float) ((t - 3.4) / 0.3));
            float unsquint = Math.max(0f, Math.min(1f, (float) ((t - 5.8) / 0.3)));
            eyeOpen = 1f - 0.5f * squint + 0.5f * unsquint;
            float tilt = 0f;
            if (t > 3.7 && t < 4.0) {
                tilt = -12f * (float) ((t - 3.7) / 0.3);
            } else if (t >= 4.0 && t < 4.7) {
                tilt = -12f;
            } else if (t >= 4.7 && t < 5.2) {
                tilt = -12f + 24f * (float) ((t - 4.7) / 0.5);
            } else if (t >= 5.2 && t < 5.9) {
                tilt = 12f;
            } else if (t >= 5.9 && t < 6.2) {
                tilt = 12f * (1f - (float) ((t - 5.9) / 0.3));
            }
            headSide = tilt;
        }

        if (t > 7.0) {
            eyeOpen = 1f;
            nextStage(time);
        }
    }

    // C: goes to the window and admires the view
    private void animateC(double t, double time) {
        float leanMax = 15f;
        float lookMax = 35f;
        
        // phone to window
        float dx = C_STOP_X - B_STOP_X;
        float dz = C_STOP_Z - B_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        // turn to face window
        float turn = Math.min(1f, (float) (t / 0.4));
        heading = FACE_BACK + (travelHeading - FACE_BACK) * turn;
        headForward = -20f * (1f - turn);
        headSide = 0f;
        leanSide = 0f;
        eyeOffsetX = 0f;

        // roll to window
        float roll = Math.max(0f, Math.min(1f, (float) ((t - 0.4) / 3.0)));
        posX = B_STOP_X + dx * roll;
        posZ = B_STOP_Z + dz * roll;

        if (t < 3.4) { // rock back 
            float leanIn = Math.min(1f, (float) (t / 0.4));
            leanForward = leanMax * leanIn - 12f * (float) Math.sin(Math.PI * leanIn);
            earSwing = 8f * leanIn;
            if (roll > 0 && roll < 1) {
                float skip = Math.abs((float) Math.sin((t - 0.4) * 10));
                breathY += 0.06f * skip;
                breathXZ -= 0.03f * skip;
            }
        } else { // brake
            float brake = Math.min(1f, (float) ((t - 3.4) / 1.2));
            float rock = (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            leanForward = leanMax * rock;
            earSwing = 14f * rock;
        }

        if (t > 3.6) { // turn to window
            heading = travelHeading + (FACE_BACK - travelHeading) * Math.min(1f, (float) ((t - 3.6) / 0.6));
        }

        if (t < 4.4) { // head continuously faces window on path there
            headTurn = (float) Math.toDegrees(Math.atan2(0f - posX, -15f - posZ)) - heading;
            if (headTurn > 180) headTurn -= 360;
            if (headTurn < -180) headTurn += 360;
            headTurn *= turn;
        } else {
            headTurn = 0f;
        }

        if (t > 4.4) { // admire view
            // squash and stretch
            float g = Math.min(1f, (float) ((t - 4.4) / 0.6));
            float spring = (float) (Math.sin(g * Math.PI * 3) * (1 - g));
            breathY += 0.15f * spring;
            breathXZ -= 0.07f * spring;

            // wowed by view
            float wow = Math.min(1f, (float) ((t - 4.4) / 0.3));
            float calm = Math.max(0f, Math.min(1f, (float) ((t - 8.8) / 0.4)));
            float amazed = wow * (1f - calm);
            eyeOpen = 1f + 0.6f * amazed;
            headForward = -15f * amazed;
            earDroop = 160f - 100f * amazed + 25f * (float) Math.sin(t * 18) * amazed;

            // antenna lights up green
            boolean lightUp = ((int) (t * 6)) % 2 == 0;
            sprout.setMaterial(amazed > 0.5f && lightUp ? MaterialConstants.antennaGreen : MaterialConstants.antennaOn);

            // looks left and right
            float look = 0f;
            if (t > 4.8 && t < 5.4) {
                look = -lookMax * (float) ((t - 4.8) / 0.6);
            } else if (t >= 5.4 && t < 6.4) {
                look = -lookMax;
            } else if (t >= 6.4 && t < 7.2) {
                look = -lookMax + 2f * lookMax * (float) ((t - 6.4) / 0.8);
            } else if (t >= 7.2 && t < 8.2) {
                look = lookMax;
            } else if (t >= 8.2 && t < 9.0) {
                look = lookMax * (1f - (float) ((t - 8.2) / 0.8));
            }
            heading = FACE_BACK + look;
            eyeOffsetX = look / lookMax * 0.15f;
            headSide = look * 0.4f;
            leanSide = look * 0.2f;

            if (t > 4.8 && t < 9.0) { // bounce while looking
                float bounce = Math.abs((float) Math.sin((t - 4.8) * 7.0));
                breathY += 0.08f * bounce;
                breathXZ -= 0.04f * bounce;
                leanSide += 4f * (float) Math.sin((t - 4.8) * 14.0);
            }

            if (t > 9.2) { // sigh after 
                float s = Math.min(1f, (float) ((t - 9.2) / 0.6));
                float sigh = (float) Math.sin(Math.PI * s);
                breathY *= 1f - 0.08f * sigh;
                headForward += 6f * sigh;
                eyeOpen = 1f - 0.5f * sigh;
            }
        }

        if (t > 10.0) {
            eyeOpen = 1f;
            earDroop = 160f;
            headForward = 0f;
            headSide = 0f;
            leanSide = 0f;
            eyeOffsetX = 0f;
            sprout.setMaterial(MaterialConstants.antennaOn);
            nextStage(time);
        }
    }

    // D: heads towards area 3
    private void animateD(double t, double time) {
        float leanMax = 10f;
        float dx = D_STOP_X - C_STOP_X;
        float dz = D_STOP_Z - C_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));
        float faceStatue = (float) Math.toDegrees(Math.atan2(STATUE_X - D_STOP_X, STATUE_Z - D_STOP_Z));
        
        // turn away from window and roll away
        heading = FACE_BACK + (travelHeading - FACE_BACK) * Math.min(1f, (float) (t / 0.4));
        headForward = 0f;
        headSide = 0f;
        float roll = Math.max(0f, Math.min(1f, (float) ((t - 0.4) / 2.0)));
        posX = C_STOP_X + dx * roll;
        posZ = C_STOP_Z + dz * roll;

        if (t > 0.4 && t < 2.4) {
            float leanIn = Math.min(1f, (float) ((t - 0.4) / 0.3));
            leanForward = leanMax * leanIn;
            earSwing = 6f * leanIn;
        } else if (t >= 2.4) { // brake   
            float brake = Math.min(1f, (float) ((t - 2.4) / 1.0));
            float rock = (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            leanForward = leanMax * rock;
            earSwing = 10f * rock;
        }

        if (t > 2.5) heading = travelHeading + (faceStatue - travelHeading) * Math.min(1f, (float) ((t - 2.5) / 0.5));

        if (t > 3.4) { // is fearful but curious
            float fear = Math.min(1f, (float) ((t - 3.4) / 0.5));
            breathY *= 1f - 0.12f * fear;
            breathXZ *= 1f + 0.06f * fear;
            leanForward = -6f * fear;
            headSide = 10f * fear;
            headForward = 6f * fear;
            eyeOpen = 1f + 0.15f * fear;
        }

        if (t > 4.5) { nextStage(time); }
    }

    // E: meets the statue, gets scared
    private void animateE(double t, double time) {
        float faceStatue = (float) Math.toDegrees(Math.atan2(STATUE_X - D_STOP_X, STATUE_Z - D_STOP_Z));
        float dx = E_STOP_X - D_STOP_X;
        float dz = E_STOP_Z - D_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        heading = faceStatue + (travelHeading - faceStatue) * Math.min(1f, (float) (t / 0.4));

        // slowly creep forward in shuffles
        float s = Math.max(0f, Math.min(1f, (float) ((t - 0.4) / 6.0)));
        float roll = s - (float) (Math.sin(Math.PI * 2.0 * 4 * s) / (Math.PI * 2.0 * 4));
        posX = D_STOP_X + dx * roll;
        posZ = D_STOP_Z + dz * roll;

        // turn to face statue
        if (t > 5.6) heading = travelHeading + (FACE_BACK - travelHeading) * Math.min(1f, (float) ((t - 5.6) / 0.6));

        // head keeps watching the statue the whole time
        headTurn = (float) Math.toDegrees(Math.atan2(STATUE_X - posX, STATUE_Z - posZ)) - heading;
        if (headTurn > 180) headTurn -= 360;
        if (headTurn < -180) headTurn += 360;

        float crouch = 1f - Math.min(1f, (float) (t / 0.5));
        breathY *= 1f - 0.12f * crouch;
        breathXZ *= 1f + 0.06f * crouch;
        leanForward = -6f * crouch + 5f * (1f - crouch);
        headForward = 6f;
        headSide = 10f * crouch + 12f * (1f - crouch) * (float) Math.sin(t * 1.5);
        eyeOpen = 1.15f;

        if (t > 6.5) { // statue face changes, robot gets scared and jumps
            float jump = Math.min(1f, (float) ((t - 6.5) / 0.15));
            breathY *= 1f + 0.45f * jump;
            breathXZ *= 1f - 0.15f * jump;
            eyeOpen = 1.15f + 0.35f * jump;
            earDroop = 160f - 140f * jump;
            leanForward = 5f - 23f * jump;
            headForward = 6f - 18f * jump;
            headSide *= 1f - jump;
            sprout.setMaterial(((int) (t * 10)) % 2 == 0 ? MaterialConstants.antennaRed : MaterialConstants.antennaOff);
        }

        if (t > 7.2) { nextStage(time); }
    }

    // F: hurries to the back of area 3 then reappears at A
    private void animateF(double t, double time) {
        float dx = F_STOP_X - E_STOP_X;
        float dz = F_STOP_Z - E_STOP_Z;
        float runHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        // spin around whichever way is faster
        float turnBy = runHeading - FACE_BACK;
        if (turnBy > 180) turnBy -= 360;
        if (turnBy < -180) turnBy += 360;
        heading = FACE_BACK + turnBy * Math.min(1f, (float) (t / 0.2));

        // runs fast away
        float run = Math.max(0f, Math.min(1f, (float) ((t - 0.15) / 1.2)));
        posX = E_STOP_X + dx * run;
        posZ = E_STOP_Z + dz * run;

        // leaning backward
        float tilt = Math.min(1f, (float) (t / 0.25));
        leanForward = -18f - 10f * tilt;
        headForward = 12f * tilt;
        headSide = 0f;
        eyeOpen = 1.5f;
        earDroop = 35f;
        earSwing = -35f * tilt;

        // bouncing while running
        float bounce = run < 1 ? Math.abs((float) Math.sin(t * 16)) : 0f;
        breathY *= 1.28f - 0.1f * tilt + 0.15f * bounce;
        breathXZ *= 0.9f - 0.05f * bounce;
        sprout.setMaterial(((int) (t * 10)) % 2 == 0 ? MaterialConstants.antennaRed : MaterialConstants.antennaOff);

        if (t > 3.5) { // pause before return
            earSwing = 0f;
            nextStage(time);
        }
    }

    public float getX() { return posX; }
    public float getZ() { return posZ; }

    public void render(GL3 gl) {
        root.draw(gl);
    }
}