package model;

import gmaths.*;

/**
 * Contains materials used in the scene. 
 * Bright white light source and dull white light source have been taken from the lab materials provided by Dr Steve Maddock..
 * Additional materials have been added by me.
 * 
 * @author Emily Huang
 */

public class MaterialConstants {
    
    // FROM TUTORIAL MATERIALS
    public static final Material dullWhiteLightSource = new Material(
        new Vec3(0.2f,0.2f,0.2f),
        new Vec3(0.5f,0.5f,0.5f),
        new Vec3(1.0f,1.0f,1.0f),
        20
    );
    // FROM TUTORIAL MATERIALS
    public static final Material brightWhiteLightSource = new Material(
        new Vec3(1,1,1),
        new Vec3(1,1,1),
        new Vec3(1,1,1),
        new Vec3(0.5f,0.5f,0.5f),
        32
    );

    // MY materials:
    public static final Material worldLightOff = new Material(
        new Vec3(0.08f, 0.08f, 0.1f),
        new Vec3(0f, 0f, 0f),
        new Vec3(0f, 0f, 0f), 
        32f
    );

    public static final Material spotLight = new Material(
        new Vec3(0f, 0f, 0f), 
        new Vec3(1f, 0.95f, 0.75f), 
        new Vec3(1f, 0.95f, 0.75f), 
        32f
    );

    // Outside planes, never dark:
    public static final Material outside = new Material(
        new Vec3(1f, 1f, 1f),
        new Vec3(1f, 1f, 1f),
        new Vec3(0f, 0f, 0f),
        1f
    );

    // Walls of area 1 (cream)
    public static final Material creamWall = new Material (
        new Vec3(0.3f, 0.27f, 0.22f),
        new Vec3(0.96f, 0.92f, 0.85f),
        new Vec3(0.15f, 0.15f, 0.15f),
        16f
    );

    // Walls of area 3 (dark brown)
    public static final Material darkBrownWall = new Material (
        new Vec3(0.20f, 0.13f, 0.09f),
        new Vec3(0.46f, 0.33f, 0.23f),
        new Vec3(0.08f, 0.08f, 0.08f),
        8f
    );

    public static final Material creamCeiling = new Material(
        new Vec3(0.9f, 0.85f, 0.75f),
        new Vec3(0.96f, 0.92f, 0.85f),
        new Vec3(0f, 0f, 0f),
        1f
    );

    public static final Material lightBrownCeiling = new Material(
        new Vec3(0.8f, 0.75f, 0.66f),
        new Vec3(0.8f, 0.75f, 0.66f),
        new Vec3(0f, 0f, 0f),
        1f
    );

    public static final Material darkBrownCeiling = new Material(
        new Vec3(0.46f, 0.33f, 0.23f),
        new Vec3(0.46f, 0.33f, 0.23f),
        new Vec3(0f, 0f, 0f),
        1f
    );

    public static final Material plainDull = new Material(
        new Vec3(1f, 1f, 1f), 
        new Vec3(1f, 1f, 1f), 
        new Vec3(0.2f, 0.2f, 0.2f), 
        8f
    );

    public static final Material woodFloor = new Material(
        new Vec3(1f, 1f, 1f), 
        new Vec3(1f, 1f, 1f), 
        new Vec3(0.5f, 0.45f, 0.38f), 
    24f
    );

    public static final Material marbleFloor = new Material(
        new Vec3(1f, 1f, 1f), 
        new Vec3(1f, 1f, 1f), 
        new Vec3(0.5f, 0.45f, 0.38f), 
        16f
    );

    public static final Material grassFloor = new Material(
        new Vec3(1f, 1f, 1f), 
        new Vec3(1f, 1f, 1f), 
        new Vec3(0.1f, 0.1f, 0.1f), 
        16f
    );

    public static final Material robotMetal = new Material(
        new Vec3(0.35f, 0.35f, 0.38f),
        new Vec3(0.88f, 0.90f, 0.93f), 
        new Vec3(0.85f, 0.85f, 0.90f),
        32f
    );

    public static final Material phonePlastic = new Material(
        new Vec3(0.773f, 0.780f, 0.765f), 
        new Vec3(0.773f, 0.780f, 0.765f), 
        new Vec3(0.2f, 0.2f, 0.2f), 
        32f
    );
    
    public static final Material phoneStand = new Material(
        new Vec3(0.2f, 0.2f, 0.3f), 
        new Vec3(0.2f, 0.2f, 0.3f), 
        new Vec3(0.2f, 0.2f, 0.2f), 
        32f
    );
    
    public static final Material phoneScreen = new Material(
        new Vec3(1f, 1f, 1f), 
        new Vec3(1f, 1f, 1f), 
        new Vec3(0.7f, 0.7f, 0.7f),
        new Vec3(1f, 1f, 1f), 
        64f
    );

    public static final Material robotEye = new Material(
        new Vec3(0.1f, 0.15f, 0.2f),
        new Vec3(0.5f, 0.8f, 1f),
        new Vec3(0.6f, 0.6f, 0.6f),
        new Vec3(0.45f, 0.8f, 1f),
        64f
    );

    public static final Material robotEyeDim = new Material(
        new Vec3(0.06f, 0.09f, 0.12f),
        new Vec3(0.3f, 0.5f, 0.6f),
        new Vec3(0.45f, 0.45f, 0.45f),
        new Vec3(0.22f, 0.4f, 0.5f),
        48f
    );

    public static final Material robotEyeOff = new Material(
        new Vec3(0.03f, 0.04f, 0.05f),
        new Vec3(0.12f, 0.16f, 0.2f),
        new Vec3(0.3f, 0.3f, 0.3f),
        new Vec3(0f, 0f, 0f),
        32f
    );

    public static final Material robotVisor = new Material(
        new Vec3(0f, 0f, 0f),           
        new Vec3(0f, 0f, 0f),
        new Vec3(0f, 0f, 0f),
        1f
    );

    public static final Material antennaOff = new Material(
        new Vec3(0.08f, 0.08f, 0.08f),
        new Vec3(0.22f, 0.22f, 0.24f),
        new Vec3(0.2f, 0.2f, 0.2f),
        new Vec3(0f, 0f, 0f),
        8f
    );

    public static final Material antennaOn = new Material(
        new Vec3(0.2f, 0.2f, 0.2f),
        new Vec3(0.8f, 0.92f, 1f),
        new Vec3(1f, 1f, 1f),
        new Vec3(0.5f, 0.75f, 1f),
        64f
    );

    public static final Material antennaRed = new Material(
        new Vec3(0.2f, 0.02f, 0.02f),
        new Vec3(1f, 0.05f, 0.05f),
        new Vec3(1f, 0.5f, 0.5f),
        new Vec3(1f, 0.02f, 0.02f),
        64f
    );

    public static final Material antennaGreen = new Material(
        new Vec3(0.02f, 0.2f, 0.02f),
        new Vec3(0.05f, 1f, 0.2f),
        new Vec3(0.5f, 1f, 0.5f),
        new Vec3(0.02f, 1f, 0.08f),
        64f
    );
    // End of additional materials

}