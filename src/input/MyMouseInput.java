package input;

import java.awt.*;
import java.awt.event.*;

public class MyMouseInput extends MouseMotionAdapter{
    private Camera camera;
    private Point lastPoint = null;

     // Leftover accumulation from mouse movement, so camera more smooth
    private float accX = 0f;
    private float accY = 0f;

    public MyMouseInput(Camera camera) {
        this.camera = camera;
    }

    /**  
     * mouse is used to control the camera's positioning
     * @param e the mouse event
     */

    public void mouseDragged(MouseEvent e) {
        Point ms = e.getPoint();
        if (lastPoint != null) {
            accX += (ms.x - lastPoint.x);
            accY += (ms.y - lastPoint.y);

            float degPerPixel = camera.getMouseSensitivity();
            float radPerPixel = (float)Math.toRadians(degPerPixel);

            float dYaw   = accX * radPerPixel;
            float dPitch = accY * radPerPixel;
            
            // reset accumulated movement
            accX = 0f;
            accY = 0f;

            camera.updateYawPitch(dYaw, -dPitch);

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
