package objects;

import model.*; 
import input.*;
import gmaths.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.Texture;

/**
 * Area Three
 * 
 * This area contains a statue and a moving spotlight. 
 * The flooring is made up of a repeating marble lattice pattern. 
 * 
 * @author Emily Huang 
 */

public final class AreaThree extends SceneObject {

    private Statue statue;

    public AreaThree(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        super(light, camera, textures);
        statue = new Statue(gl, light, camera, textures, new Vec3(25f, 0f, -7.8f));
    }

    public void update(double time) {
        statue.update(time);
    }

    public void render(GL3 gl) {
        statue.render(gl);
    }

    public void setSpotLight(Light spot) {
        statue.setSpotLight(spot);
    }

    public void setRobotNear(boolean near) {
        statue.setRobotNear(near);
    }
}
