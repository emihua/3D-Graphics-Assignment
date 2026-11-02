package input;

import java.awt.*;
import java.awt.event.*;

public class MyMouseInput extends MouseMotionAdapter{
    private Camera camera;
    private Point lastPoint = null;

    public MyMouseInput(Camera camera) {
        this.camera = camera;
    }

    /**  
     * mouse is used to control the camera's positioning
     * @param e the mouse event
     */

    public void mouseDragged(MouseEvent e) {
        Point ms = e.getPoint();
        float sensitivity = camera.getMouseSensitivity();
        if (lastPoint != null) {
            int dx = (int) ((ms.x - lastPoint.x) * sensitivity);
            int dy = (int) ((ms.y - lastPoint.y) * sensitivity);
            camera.updateYawPitch(dx, -dy);
        }
        lastPoint = ms;
    }

    /**  
     * mouse is used to control the camera's positioning
     * @param e the mouse event
     */
    public void mouseMoved(MouseEvent e) {   
        lastPoint = e.getPoint(); 
    }
}
