package objects;

import gmaths.*;
import input.*;
import model.*;
import com.jogamp.opengl.*;

/**
 * 
 * Robot which moves through the scene. 
 * It is inspired by a combination of the robot from WALL-E and a rabbit.
 * This robot starts in area 1 and is asleep until the user presses the 'O' key to start the animation. 
 * In area 1, it moves slowly towards the phone, which lights up when the robot is near to open a new message onto the screen. 
 * After viewing the message, the robot moves to area 2, it is happy and looks around outside the window taking in the view. 
 * Finally it moves to area 3, where it curiously looks at the statue and tries to follow the spotlight?? when it gets close to the statue and the statues face changes, the robot blushes and runs away.
 * Once the robot has left the statue, it resets back to area 1 and the user may play the animation again.
 * At any time, the animation may be paused by pressing the 'P' key and resumed by pressing 'P' again.
 * The animation may also be reset at any time by pressing the 'R' key.
 * 
 * @author Emily Huang
 */

// public class Robot extends SceneObject{

//     // Robot body parts: 
//     private static final float BODY_W = 1.5f;
//     private static final float BODY_H = 2.5f;
//     private static final float BODY_D = 1.5f;

//     private static final float HEAD_W = 1.5f;
//     private static final float HEAD_H = 1.5f;
//     private static final float HEAD_D = 1.5f;

//     private static final float EYE_W = 0.3f;
//     private static final float EYE_H = 0.3f;
//     private static final float EYE_D = 0.1f;

//     private static final float EAR_W = 0.3f;
//     private static final float EAR_H = 0.3f;
//     private static final float EAR_D = 0.1f;

//     private static final float ARM_W = 0.3f;
//     private static final float ARM_H = 1.5f;
//     private static final float ARM_D = 0.3f;

//     private static final float TAIL_R = 1.0f; // Rolls around on the tail, so radius is used instead of width/height/depth
    
// }
