package model;

import gmaths.*;
import com.jogamp.opengl.util.texture.*;

/**
 * The contents of this class are directly from the lab materials provided by Dr Steve Maddock. 
 * This code is not my own work.
 */

public class MaterialConstants {
    
    public static final Material dullWhiteLightSource = new Material(
        new Vec3(0.2f,0.2f,0.2f),
        new Vec3(0.5f,0.5f,0.5f),
        new Vec3(1.0f,1.0f,1.0f),20);

    public static final Material brightWhiteLightSource = new Material(
        new Vec3(1,1,1),new Vec3(1,1,1),
        new Vec3(1,1,1),new Vec3(0.5f,0.5f,0.5f), 32);

    public static final Material pearl = new Material(
        new Vec3(0.25f,0.20725f,0.20725f),
        new Vec3(1,0.829f,0.829f),
        new Vec3(0.296648f,0.296648f,0.296648f),
        0.088f*128f);
      
    public static final Material gold = new Material(
        new Vec3(0.24725f, 0.1995f, 0.0745f),
        new Vec3(0.75164f, 0.60648f, 0.22648f),
        new Vec3(0.628281f,0.555802f, 0.366065f),
        0.4f*128f);   

    // Additional materials added by Emily Huang:



}