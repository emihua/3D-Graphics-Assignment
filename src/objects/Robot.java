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
 * 
 * @author Emily Huang
 */
public final class Robot extends SceneObject {

    private static final float TAIL_R = 0.33f; 
    private static final float BODY_W = 3.5f, BODY_H = 3.6f, BODY_D = 3.5f;
    private static final float HEAD_W = 3.2f, HEAD_H = 2.5f, HEAD_D = 2.5f;
    private static final float VISOR_W = HEAD_W * 0.75f, VISOR_H = HEAD_H * 0.65f, VISOR_D = HEAD_D * 0.5f;
    private static final float EYE_W = 0.6f, EYE_H = 0.77f, EYE_D = 0.15f;
    private static final float EAR_W = 0.35f, EAR_H = 3.2f, EAR_D = 1.1f;
    private static final float STALK_W = 0.1f, STALK_H = 0.27f, SPROUT_R = 0.15f;

    private static final float VISOR_Z = HEAD_D * 0.3f;
    private static final float EYE_X = 0.65f; // eyes either side of the middle
    private static final float EYE_Y = 0.05f;
    private static final float EYE_Z = VISOR_Z + VISOR_D / 2f * 0.74f;
    private static final float EYE_TURN = 18f; // eyes angled to follow the visor's curve
    private static final float EYE_TILT = 4f; // to follow visor curve
    private static final float EAR_X = HEAD_W / 2f * 0.8f; // ear hinges at the sides of the head
    private static final float EAR_Y = HEAD_H / 2f * 0.6f; 
    private static final float NECK_Y = BODY_H / 2f * 0.75f; // height of the neck above the body's centre
    private static final float STATUE_X = 25f, STATUE_Z = -7.8f;
    
    private float lastX = START_X, lastZ = START_Z; // tracking where last position is

    private SGNode root;
    private SGTransformNode move, tailSpin, lean, headTilt, breathe, neck;
    private SGTransformNode eyeL, eyeR, earL, earR;
    private Model eye, sprout;

    // starting position
    private static final float START_X = -33f, START_Z = 8f, START_HEADING = 90f;
    private float posX = START_X, posZ = START_Z, heading = START_HEADING;
    private float leanForward = 0f, leanSide = 0f;// whole robot about the tail
    private float headForward = 0f, headSide = 0f, headTurn = 0f; // head, about the neck
    private float eyeOffsetX = 0f, eyeOffsetY = 0f;// eyes slide relative to the head
    private float eyeOpen = 1f;
    private float earDroopL = 160f, earDroopR = 160f;
    private float earSwingL = 0f, earSwingR = 0f;
    private float breathXZ = 1f, breathY = 1f; // body breathing scale
    private float tailRoll = 0f;

    private boolean awake = false;
    private int stage = 0;
    private double stageStart = 0;
    private double lastTime = 0;

    public Robot(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures);

        Shader texShader   = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_plane.txt");
        Shader plainShader = new Shader(gl, "assets/shaders/vs_cube_01.txt", "assets/shaders/fs_robot.txt");

        Model body = makeSphere(gl, "robotBody", new Mat4(1), texShader, MaterialConstants.robotMetal, "robot");
        Model head = makeSphere(gl, "robotHead", new Mat4(1), texShader, MaterialConstants.robotMetal, "robot");
        Model tail = makeSphere(gl, "robotTail", new Mat4(1), texShader, MaterialConstants.robotMetal, "tobot");
        Model visor = makeSphere(gl, "robotVisor", new Mat4(1), plainShader, MaterialConstants.robotVisor);
        Model ear = makeSphere(gl, "robotEar", new Mat4(1), plainShader, MaterialConstants.robotMetal);
        Model stalk = makeSphere(gl, "robotStalk", new Mat4(1), plainShader, MaterialConstants.robotMetal);
        sprout = makeSphere(gl, "robotSprout", new Mat4(1), plainShader, MaterialConstants.antennaOff);
        eye = makeSphere(gl, "robotEye", new Mat4(1), plainShader, MaterialConstants.robotEyeOff);

        root = new SGNameNode("robot");
        move = new SGTransformNode("move", new Mat4(1));

        SGTransformNode tailPlace = new SGTransformNode("tailPlace", Mat4Transform.translate(0f, TAIL_R, 0f));
        tailSpin = new SGTransformNode("tailSpin", new Mat4(1));
        SGTransformNode tailShape = new SGTransformNode("tailShape",
            Mat4Transform.scale(TAIL_R * 2f, TAIL_R * 2f, TAIL_R * 2f));

        lean = new SGTransformNode("lean", new Mat4(1));

        SGTransformNode bodyPlace = new SGTransformNode("bodyPlace",
            Mat4Transform.translate(0f, TAIL_R * 0.2f + BODY_H / 2f, 0f));
        breathe = new SGTransformNode("breathe", new Mat4(1));
        
        SGTransformNode bodyShape = new SGTransformNode("bodyShape",
            Mat4.multiply(
                Mat4Transform.rotateAroundY(180), Mat4Transform.scale(BODY_W, BODY_H, BODY_D)));
        neck = new SGTransformNode("neck", Mat4Transform.translate(0f, NECK_Y, 0f));
        headTilt = new SGTransformNode("headTilt", new Mat4(1));
        SGTransformNode headPlace = new SGTransformNode("headPlace",
            Mat4Transform.translate(0f, HEAD_H / 2f * 0.75f, 0f));
        SGTransformNode headShape = new SGTransformNode("headShape",
            Mat4.multiply(
                Mat4Transform.rotateAroundY(180), 
                Mat4Transform.scale(HEAD_W, HEAD_H, HEAD_D)));
        SGTransformNode visorShape = new SGTransformNode("visorShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, 0f, VISOR_Z), 
                Mat4Transform.scale(VISOR_W, VISOR_H, VISOR_D)));

        // eyes
        eyeL = new SGTransformNode("eyeL", new Mat4(1));
        eyeR = new SGTransformNode("eyeR", new Mat4(1));
        SGTransformNode eyeLShape = new SGTransformNode("eyeLShape",
            Mat4.multiply(Mat4Transform.rotateAroundY(-EYE_TURN),
                Mat4.multiply(Mat4Transform.rotateAroundX(-EYE_TILT), 
                Mat4Transform.scale(EYE_W, EYE_H, EYE_D))));
        SGTransformNode eyeRShape = new SGTransformNode("eyeRShape",
            Mat4.multiply(Mat4Transform.rotateAroundY(EYE_TURN),
                Mat4.multiply(Mat4Transform.rotateAroundX(-EYE_TILT), 
                Mat4Transform.scale(EYE_W, EYE_H, EYE_D))));

        // ears
        SGTransformNode earLHinge = new SGTransformNode(
            "earLHinge", 
            Mat4Transform.translate(-EAR_X, EAR_Y, 0f));
        earL = new SGTransformNode("earL", new Mat4(1));
        SGTransformNode earLShape = new SGTransformNode(
            "earLShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, EAR_H / 2f, 0f), 
                Mat4Transform.scale(EAR_W, EAR_H, EAR_D)));
        SGTransformNode earRHinge = new SGTransformNode(
            "earRHinge", 
            Mat4Transform.translate(EAR_X, EAR_Y, 0f));
        earR = new SGTransformNode("earR", new Mat4(1));
        SGTransformNode earRShape = new SGTransformNode(
            "earRShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, EAR_H / 2f, 0f), 
                Mat4Transform.scale(EAR_W, EAR_H, EAR_D)));

        // antenna
        SGTransformNode antennaBase = new SGTransformNode("antennaBase",
            Mat4Transform.translate(0f, HEAD_H / 2f * 0.95f, 0f));
        SGTransformNode stalkShape = new SGTransformNode(
            "stalkShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, STALK_H / 2f, 0f), 
                Mat4Transform.scale(STALK_W, STALK_H, STALK_W)));
        SGTransformNode sproutShape = new SGTransformNode(
            "sproutShape",
            Mat4.multiply(
                Mat4Transform.translate(0f, STALK_H, 0f), 
                Mat4Transform.scale(SPROUT_R * 2f, SPROUT_R * 1.4f, SPROUT_R * 2f)));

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
                                    headPlace.addChild(eyeL);
                                        eyeL.addChild(eyeLShape);
                                            eyeLShape.addChild(new SGModelNode("eyeL", eye));
                                    headPlace.addChild(eyeR);
                                        eyeR.addChild(eyeRShape);
                                            eyeRShape.addChild(new SGModelNode("eyeR", eye));
                                    headPlace.addChild(earLHinge);
                                        earLHinge.addChild(earL);
                                            earL.addChild(earLShape);
                                                earLShape.addChild(new SGModelNode("earL", ear));
                                    headPlace.addChild(earRHinge);
                                        earRHinge.addChild(earR);
                                            earR.addChild(earRShape);
                                                earRShape.addChild(new SGModelNode("earR", ear));
                                    headPlace.addChild(antennaBase);
                                        antennaBase.addChild(stalkShape);
                                            stalkShape.addChild(new SGModelNode("stalk", stalk));
                                        antennaBase.addChild(sproutShape);
                                            sproutShape.addChild(new SGModelNode("sprout", sprout));
        applyPose();
    }

    private void applyPose() {
        Mat4 m = Mat4Transform.translate(posX, 0f, posZ);
        move.setTransform(Mat4.multiply(m, Mat4Transform.rotateAroundY(heading)));

        tailSpin.setTransform(Mat4Transform.rotateAroundX(tailRoll));

        lean.setTransform(Mat4.multiply(
            Mat4Transform.rotateAroundX(leanForward), Mat4Transform.rotateAroundZ(-leanSide))
        );
        
        breathe.setTransform(Mat4Transform.scale(breathXZ, breathY, breathXZ));
        neck.setTransform(Mat4Transform.translate(0f, NECK_Y * breathY, 0f));

        float headXZ = 1f + (breathXZ - 1f) * 0.6f;
        float headY  = 1f + (breathY  - 1f) * 0.6f;
        headTilt.setTransform(Mat4.multiply(Mat4Transform.rotateAroundY(headTurn), Mat4.multiply(
            Mat4Transform.rotateAroundX(headForward), Mat4.multiply(
            Mat4Transform.rotateAroundZ(-headSide),
            Mat4Transform.scale(headXZ, headY, headXZ)))));

        Mat4 eyeSquash = Mat4Transform.scale(1f, eyeOpen, 1f + Math.abs(eyeOffsetX) * 20f);
        eyeL.setTransform(Mat4.multiply(
            Mat4Transform.translate(-EYE_X + eyeOffsetX, EYE_Y + eyeOffsetY, EYE_Z), eyeSquash));
        eyeR.setTransform(Mat4.multiply(
            Mat4Transform.translate( EYE_X + eyeOffsetX, EYE_Y + eyeOffsetY, EYE_Z), eyeSquash));

        earL.setTransform(Mat4.multiply(Mat4Transform.rotateAroundX(earSwingL), Mat4Transform.rotateAroundZ( earDroopL)));
        earR.setTransform(Mat4.multiply(Mat4Transform.rotateAroundX(earSwingR), Mat4Transform.rotateAroundZ(-earDroopR)));

        root.update();
    }

    // Animation methods: 
    public void start() {
        if (!awake) {
            awake = true;
            stage = 0;
            stageStart = lastTime;
        }
    }

    // reset to starting position
    public void reset() {
        awake = false;
        stage = 0;
        posX = START_X;
        posZ = START_Z;
        heading = START_HEADING;
        leanForward = 0f;
        leanSide = 0f;
        eyeOffsetX = 0f;
        eyeOffsetY = 0f;
        lastX = START_X; 
        lastZ = START_Z;
        applyPose();
    }

    // Moves on to the next stage
    private void nextStage(double time) {
        stage++;
        stageStart = time;
        if (stage > 5) {
            reset();
        }
    }

    public void update(double time) {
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
        
        float mx = posX - lastX, mz = posZ - lastZ;
        tailRoll += (float) Math.toDegrees((float) Math.sqrt(mx * mx + mz * mz) / TAIL_R);
        lastX = posX;
        lastZ = posZ;

        applyPose();
    }

    // sleeping animation: 
    private static final float BREATH_SPEED     = 1.6f;
    private static final float BREATH_WIDEN     = 0.04f;
    private static final float BREATH_RISE      = 0.025f;
    private static final float SLEEP_HEAD_SIDE  = 20f;
    private static final float SLEEP_HEAD_FWD   = 8f;
    private static final float SLEEP_HEAD_SWAY  = 3f;

    private void sleeping(double time) {
        float breath = (float) Math.sin(time * BREATH_SPEED);
        breathXZ = 1f + BREATH_WIDEN * breath;
        breathY = 1f + BREATH_RISE * breath;
        headSide = SLEEP_HEAD_SIDE + SLEEP_HEAD_SWAY * breath;
        headForward = SLEEP_HEAD_FWD + SLEEP_HEAD_SWAY * 0.5f * breath;
        eyeOpen = 0.12f;
        eye.setMaterial(MaterialConstants.robotEyeOff);
        sprout.setMaterial(MaterialConstants.antennaOff);
        earDroopL = 160f;
        earDroopR = 160f;
        earSwingL = 0f;
        earSwingR = 0f;
        leanForward = 0f;
        leanSide = 0f;
    }

    // A: Robbie wakes up
    private void animateA(double t, double time) {
        // eyes open between 0.3 and 1.2 seconds
        float open = (float) ((t - 0.3) / 1.2);
        if (open < 0) open = 0;
        if (open > 1) open = 1;
        eyeOpen = 0.12f + 0.88f * open;   

        // lift head up
        float wake = (float) (t / 2.0);
        if (wake > 1) wake = 1;
        headSide = SLEEP_HEAD_SIDE * (1f - wake);
        headForward = SLEEP_HEAD_FWD  * (1f - wake);

        // blinking
        if ((t > 2.0 && t < 2.15) || (t > 2.5 && t < 2.65)) {
            eyeOpen = 0.1f;
        }

        // eyes turn on
        if (t < 0.5) {
            eye.setMaterial(MaterialConstants.robotEyeOff);
        } else if (t < 1.2) {
            boolean flick = ((int) (t * 12)) % 3 != 0;
            eye.setMaterial(flick ? MaterialConstants.robotEyeDim : MaterialConstants.robotEyeOff);
        } else if (t < 1.8) {
            eye.setMaterial(MaterialConstants.robotEyeDim);
        } else {
            eye.setMaterial(MaterialConstants.robotEye);
        }

        // antenna turns on
        boolean antennaLit = t > 3.1 || (t > 2.3 && t < 2.45) || (t > 2.65 && t < 2.8);
        sprout.setMaterial(antennaLit ? MaterialConstants.antennaOn : MaterialConstants.antennaOff);

        if (t > 4.0) nextStage(time);
    }

    // B: rolls to the phone and reads the message
    private static final float B_STOP_X = -25f, B_STOP_Z = 0f;
    private static final float B_FACE_PHONE = 180f;
    private static final float B_LEAN = 10f;
    private void animateB(double t, double time) {
        // the straight line from the start to the phone
        float dx = B_STOP_X - START_X;
        float dz = B_STOP_Z - START_Z;
        float toPhone = (float) Math.toDegrees(Math.atan2(dx, dz));

        // face phone
        float turn = (float) (t / 0.3);
        if (turn > 1) turn = 1;
        heading = START_HEADING + (toPhone - START_HEADING) * turn;

        // roll to phone
        float roll = Math.max(0f, Math.min(1f, (float) ((t - 0.3) / 2.0)));
        posX = START_X + dx * roll;
        posZ = START_Z + dz * roll;

        // lean a bit forward while rolling
        if (t < 2.0) {
            float leanIn = (float) (t / 0.3);
            if (leanIn > 1) leanIn = 1;
            leanForward = B_LEAN * leanIn;
            headForward = 0f;
            earSwingL = 5f * leanIn;
            earSwingR = 5f * leanIn;
        }

        if (t >= 2.0) {
            float brake = (float) ((t - 2.0) / 1.2);
            if (brake > 1) brake = 1;
            leanForward = B_LEAN * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            headForward = 0f;

            float earRock = 10f * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            earSwingL = earRock;
            earSwingR = earRock;

            float lookUp = (float) ((t - 2.6) / 0.6);
            if (lookUp < 0) lookUp = 0;
            if (lookUp > 1) lookUp = 1;
            headForward = -20f * lookUp;
        }

        if (t > 2.2) { // face phone
            float face = (float) ((t - 2.2) / 0.8);
            if (face > 1) face = 1;
            heading = toPhone + (B_FACE_PHONE - toPhone) * face;
        }

        // eyes squint to read message
        if (t > 3.4) {
            float squint = (float) ((t - 3.4) / 0.3);
            if (squint > 1) squint = 1;
            float unsquint = (float) ((t - 5.8) / 0.3);
            if (unsquint < 0) unsquint = 0;
            if (unsquint > 1) unsquint = 1;
            eyeOpen = 1f - 0.5f * squint + 0.5f * unsquint;

            // head tilt left and right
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
    private static final float C_STOP_X = 0f, C_STOP_Z = -8f; // in front of the window
    private static final float C_FACE_WINDOW = 180f;
    private static final float C_LEAN = 15f;
    private static final float C_LOOK = 35f;
    private void animateC(double t, double time) {
        // phone to window
        float dx = C_STOP_X - B_STOP_X;
        float dz = C_STOP_Z - B_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        // turn away from the phone towards the window (0 - 0.4s)
        float turn = Math.min(1f, (float) (t / 0.4));
        heading = B_FACE_PHONE + (travelHeading - B_FACE_PHONE) * turn;
        headForward = -20f * (1f - turn); // head tilts back down from looking up at the phone
        headSide = 0f;
        leanSide = 0f;
        eyeOffsetX = 0f;

        // roll to the window (0.4 - 3.4s)
        float roll = Math.max(0f, Math.min(1f, (float) ((t - 0.4) / 3.0)));
        posX = B_STOP_X + dx * roll;
        posZ = B_STOP_Z + dz * roll;

        // rocks back, then throws himself forward and skips along happily
        if (t < 3.4) {
            float leanIn = Math.min(1f, (float) (t / 0.4));
            float anticipate = -12f * (float) Math.sin(Math.PI * leanIn);
            leanForward = C_LEAN * leanIn + anticipate;
            earSwingL = 8f * leanIn;
            earSwingR = 8f * leanIn;
            if (roll > 0 && roll < 1) {
                float skip = Math.abs((float) Math.sin((t - 0.4) * 10));
                breathY += 0.06f * skip;
                breathXZ -= 0.03f * skip;
            }
        }

        // brakes (3.4 - 4.6s)
        if (t >= 3.4) {
            float brake = Math.min(1f, (float) ((t - 3.4) / 1.2));
            leanForward = C_LEAN * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            float earRock = 14f * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            earSwingL = earRock;
            earSwingR = earRock;
        }

        // turn to window (3.6 - 4.2s)
        if (t > 3.6) {
            float face = Math.min(1f, (float) ((t - 3.6) / 0.6));
            heading = travelHeading + (C_FACE_WINDOW - travelHeading) * face;
        }

        if (t < 4.4) {
            float toWindow = (float) Math.toDegrees(Math.atan2(0f - posX, -15f - posZ));
            headTurn = toWindow - heading;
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

            // ears flapping
            float flap = 25f * (float) Math.sin(t * 18) * amazed;
            earDroopL = 160f - 100f * amazed + flap;
            earDroopR = 160f - 100f * amazed + flap;

            // antenna twinkles green
            boolean twinkle = ((int) (t * 6)) % 2 == 0;
            sprout.setMaterial(amazed > 0.5f && twinkle ? MaterialConstants.antennaGreen : MaterialConstants.antennaOn);

            // looks left and right
            float look = 0f;
            if (t > 4.8 && t < 5.4) {
                look = -C_LOOK * (float) ((t - 4.8) / 0.6);
            } else if (t >= 5.4 && t < 6.4) {
                look = -C_LOOK;
            } else if (t >= 6.4 && t < 7.2) {
                look = -C_LOOK + 2f * C_LOOK * (float) ((t - 6.4) / 0.8);
            } else if (t >= 7.2 && t < 8.2) {
                look = C_LOOK;
            } else if (t >= 8.2 && t < 9.0) {
                look = C_LOOK * (1f - (float) ((t - 8.2) / 0.8));
            }
            heading = C_FACE_WINDOW + look;
            eyeOffsetX = look / C_LOOK * 0.15f;
            headSide = look * 0.4f;
            leanSide = look * 0.2f;

            // bounce while looking
            if (t > 4.8 && t < 9.0) {
                float bounce = Math.abs((float) Math.sin((t - 4.8) * 7.0));
                breathY += 0.08f * bounce;
                breathXZ -= 0.04f * bounce;
                leanSide += 4f * (float) Math.sin((t - 4.8) * 14.0);
            }

            // sighing afterwards
            if (t > 9.2) {
                float s = Math.min(1f, (float) ((t - 9.2) / 0.6));
                float sigh = (float) Math.sin(Math.PI * s);
                breathY *= 1f - 0.08f * sigh;
                headForward += 6f * sigh;
                eyeOpen = 1f - 0.5f * sigh;
            }
        }

        if (t > 10.0) {
            eyeOpen = 1f;
            earDroopL = 160f;
            earDroopR = 160f;
            headForward = 0f;
            headSide = 0f;
            leanSide = 0f;
            eyeOffsetX = 0f;
            sprout.setMaterial(MaterialConstants.antennaOn);
            nextStage(time);
        }
    }

    // D: heads towards area 3
    private static final float D_STOP_X = 12.5f, D_STOP_Z = 0f;   // border between area 2 and 3
    private static final float D_LEAN = 10f;
    private void animateD(double t, double time) {

        float dx = D_STOP_X - C_STOP_X;
        float dz = D_STOP_Z - C_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        float turn = (float) (t / 0.4);
        if (turn > 1) turn = 1;
        heading = C_FACE_WINDOW + (travelHeading - C_FACE_WINDOW) * turn;
        headForward = 0f;
        headSide = 0f;

        float roll = (float) ((t - 0.4) / 2.0);
        if (roll < 0) roll = 0;
        if (roll > 1) roll = 1;
        posX = C_STOP_X + dx * roll;
        posZ = C_STOP_Z + dz * roll;

        if (t > 0.4 && t < 2.4) {
            float leanIn = (float) ((t - 0.4) / 0.3);
            if (leanIn > 1) leanIn = 1;
            leanForward = D_LEAN * leanIn;
            earSwingL = 6f * leanIn;
            earSwingR = 6f * leanIn;
        }

        // brakes
        if (t >= 2.4) {
            float brake = (float) ((t - 2.4) / 1.0);
            if (brake > 1) brake = 1;
            leanForward = D_LEAN * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            float earRock = 10f * (float) Math.cos(Math.PI * 2.0 * brake) * (1f - brake);
            earSwingL = earRock;
            earSwingR = earRock;
        }

        float faceStatue = (float) Math.toDegrees(Math.atan2(STATUE_X - D_STOP_X, STATUE_Z - D_STOP_Z));
        if (t > 2.5) {
            float face = (float) ((t - 2.5) / 0.5);
            if (face > 1) face = 1;
            heading = travelHeading + (faceStatue - travelHeading) * face;
        }

        // shrinks in fear but peers at it curiously (3.4 - 3.9s)
        if (t > 3.4) {
            float fear = (float) ((t - 3.4) / 0.5);
            if (fear > 1) fear = 1;
            breathY *= 1f - 0.12f * fear;
            breathXZ *= 1f + 0.06f * fear;
            leanForward = -6f * fear;
            headSide = 10f * fear;
            headForward = 6f * fear;
            eyeOpen = 1f + 0.15f * fear;
        }

        if (t > 4.5) {
            nextStage(time);
        }
    }

    // E: meets the statue, gets scared
    private static final float E_STOP_X = 25f, E_STOP_Z = -1f;   // just in front of the statue's face
    private static final float E_FACE_STATUE = 180f;             // facing the statue from the front
    private void animateE(double t, double time) {
        float faceStatue = (float) Math.toDegrees(Math.atan2(STATUE_X - D_STOP_X, STATUE_Z - D_STOP_Z));
        float dx = E_STOP_X - D_STOP_X;
        float dz = E_STOP_Z - D_STOP_Z;
        float travelHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        // body turns towards the front of the statue (0 - 0.4s)
        float turn = Math.min(1f, (float) (t / 0.4));
        heading = faceStatue + (travelHeading - faceStatue) * turn;

        // creeps forward slowly in nervous shuffles (0.4 - 6.4s)
        float s = Math.max(0f, Math.min(1f, (float) ((t - 0.4) / 6.0)));
        float roll = s - (float) (Math.sin(Math.PI * 2.0 * 4 * s) / (Math.PI * 2.0 * 4)); // stop-start
        posX = D_STOP_X + dx * roll;
        posZ = D_STOP_Z + dz * roll;

        // body turns to face the statue as he arrives (5.6 - 6.2s)
        if (t > 5.6) {
            float face = Math.min(1f, (float) ((t - 5.6) / 0.6));
            heading = travelHeading + (E_FACE_STATUE - travelHeading) * face;
        }

        // head keeps watching the statue the whole time
        float toStatue = (float) Math.toDegrees(Math.atan2(STATUE_X - posX, STATUE_Z - posZ));
        headTurn = toStatue - heading;
        if (headTurn > 180) headTurn -= 360;
        if (headTurn < -180) headTurn += 360;

        float crouch = 1f - Math.min(1f, (float) (t / 0.5));
        breathY *= 1f - 0.12f * crouch;
        breathXZ *= 1f + 0.06f * crouch;
        leanForward = -6f * crouch + 5f * (1f - crouch);
        headForward = 6f;
        headSide = 10f * crouch + 12f * (1f - crouch) * (float) Math.sin(t * 1.5);
        eyeOpen = 1.15f;

        // statue's face changes as he arrives, he jumps 0.2s later
        if (t > 6.6) {
            float jump = Math.min(1f, (float) ((t - 6.6) / 0.15));
            breathY *= 1f + 0.45f * jump;
            breathXZ *= 1f - 0.15f * jump;
            eyeOpen = 1.15f + 0.35f * jump;
            earDroopL = 160f - 140f * jump;
            earDroopR = 160f - 140f * jump;
            leanForward = 5f - 23f * jump;
            headForward = 6f - 18f * jump;
            headSide *= 1f - jump;

            boolean flash = ((int) (t * 10)) % 2 == 0;
            sprout.setMaterial(flash ? MaterialConstants.antennaRed : MaterialConstants.antennaOff);
        }

        if (t > 7.2) {
            nextStage(time);
        }
    }
    // F: hurries to the back of area 3 then reappears at A
    private static final float F_STOP_X = 28f, F_STOP_Z = 10f;
    private void animateF(double t, double time) {
        float faceStatue = E_FACE_STATUE;
        float dx = F_STOP_X - E_STOP_X;
        float dz = F_STOP_Z - E_STOP_Z;
        float runHeading = (float) Math.toDegrees(Math.atan2(dx, dz));

        // spin round the short way (0 - 0.2s)
        float turnBy = runHeading - faceStatue;
        if (turnBy > 180) turnBy -= 360;
        if (turnBy < -180) turnBy += 360;
        float turn = (float) (t / 0.2);
        if (turn > 1) turn = 1;
        heading = faceStatue + turnBy * turn;

        // runs fast (0.15 - 1.35s)
        float run = (float) ((t - 0.15) / 1.2);
        if (run < 0) run = 0;
        if (run > 1) run = 1;
        posX = E_STOP_X + dx * run;
        posZ = E_STOP_Z + dz * run;

        // throws himself forward, ears flat back
        float lunge = Math.min(1f, (float) (t / 0.25));
        leanForward = -18f - 10f * lunge;
        headForward = 12f * lunge;
        headSide = 0f;
        eyeOpen = 1.5f;
        earDroopL = 35f;
        earDroopR = 35f;
        earSwingL = -35f * lunge;
        earSwingR = -35f * lunge;

        // stays stretched and hops while running
        float hop = run < 1 ? Math.abs((float) Math.sin(t * 16)) : 0f;
        breathY *= 1.28f - 0.1f * lunge + 0.15f * hop;
        breathXZ *= 0.9f - 0.05f * hop;

        boolean flash = ((int) (t * 10)) % 2 == 0;
        sprout.setMaterial(flash ? MaterialConstants.antennaRed : MaterialConstants.antennaOff);

        if (t > 3.5) { // pause before return
            earSwingL = 0f;
            earSwingR = 0f;
            nextStage(time);
        }
    }

    public float getX() { return posX; }
    public float getZ() { return posZ; }

    public void render(GL3 gl) {
        root.draw(gl);
    }
}