package input;

import java.awt.event.*;

public class MyKeyboardInput extends KeyAdapter {
    private Camera camera;

    public MyKeyboardInput(Camera camera) {
        this.camera = camera;
    }

    /**  
     * keyboard is used to control the camera's positioning
     * @param e the key event
     */
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (e.getModifiersEx() == java.awt.event.InputEvent.SHIFT_DOWN_MASK) {
            switch (keyCode) {
                case KeyEvent.VK_W: camera.keyboardInput(Camera.Movement.FAST_FORWARD); break;
                case KeyEvent.VK_S: camera.keyboardInput(Camera.Movement.FAST_BACK); break;
                case KeyEvent.VK_A: camera.keyboardInput(Camera.Movement.FAST_LEFT); break;
                case KeyEvent.VK_D: camera.keyboardInput(Camera.Movement.FAST_RIGHT); break;
                case KeyEvent.VK_Q: camera.keyboardInput(Camera.Movement.FAST_UP); break;
                case KeyEvent.VK_E: camera.keyboardInput(Camera.Movement.FAST_DOWN); break;
            }
        } else {
            switch (keyCode) {
                case KeyEvent.VK_W: camera.keyboardInput(Camera.Movement.FORWARD); break;
                case KeyEvent.VK_S: camera.keyboardInput(Camera.Movement.BACK); break;
                case KeyEvent.VK_A: camera.keyboardInput(Camera.Movement.LEFT); break;
                case KeyEvent.VK_D: camera.keyboardInput(Camera.Movement.RIGHT); break;
                case KeyEvent.VK_Q: camera.keyboardInput(Camera.Movement.UP); break;
                case KeyEvent.VK_E: camera.keyboardInput(Camera.Movement.DOWN); break;
            }
        }
    }
}
