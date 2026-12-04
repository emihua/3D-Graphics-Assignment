package model;

import gmaths.*;
import com.jogamp.opengl.util.texture.*;

/**
 * Contains materials used in the scene. 
 * Bright white light source and dull white light source have been taken from the lab materials provided by Dr Steve Maddock..
 * Additional materials have been added by me.
 * 
 * @author Emily Huang
 */

public class MaterialConstants {
    
    public static final Material dullWhiteLightSource = new Material(
        new Vec3(0.2f,0.2f,0.2f),
        new Vec3(0.5f,0.5f,0.5f),
        new Vec3(1.0f,1.0f,1.0f),
        20
    );

    public static final Material brightWhiteLightSource = new Material(
        new Vec3(1,1,1),
        new Vec3(1,1,1),
        new Vec3(1,1,1),
        new Vec3(0.5f,0.5f,0.5f),
        32
    );

    // Additional materials:
    public static final Material spotLight = new Material(
        new Vec3(0f, 0f, 0f), 
        new Vec3(1f, 0.95f, 0.75f), 
        new Vec3(1f, 0.95f, 0.75f), 
        32f
    );

    public static final Material creamWall = new Material (
        new Vec3(0.3f, 0.27f, 0.22f),
        new Vec3(0.96f, 0.88f, 0.74f),
        new Vec3(0.15f, 0.15f, 0.15f),
        8f
    );

    public static final Material darkBrownWall = new Material (
        new Vec3(0.12f, 0.07f, 0.04f),
        new Vec3(0.23f, 0.14f, 0.09f),
        new Vec3(0.08f, 0.08f, 0.08f),
        8f
    );

    // End of additional materials

}