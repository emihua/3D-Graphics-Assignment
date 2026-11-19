package model;

import com.jogamp.opengl.*;

/**
 * The contents of this class are directly from the lab materials provided by Dr Steve Maddock. 
 * This code is not my own work.
 */

public class SGModelNode extends SGNode {

  protected Model model;

  public SGModelNode(String name, Model m) {
    super(name);
    model = m; 
  }

  public void draw(GL3 gl) {
    model.render(gl, worldTransform);
    for (int i=0; i<children.size(); i++) {
      children.get(i).draw(gl);
    }
  }

}