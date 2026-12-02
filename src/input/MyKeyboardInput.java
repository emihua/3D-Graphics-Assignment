package input;

import java.awt.event.*;

public class MyKeyboardInput extends KeyAdapter {
    private Camera camera;
    public static boolean spotOn = true; // added to allow toggling of the spotlight on and off with the 'L' key
    public static boolean dim = false; // added to allow the spotlight to be dimmed when the 'K' key is pressed

    public MyKeyboardInput(Camera camera) {
        this.camera = camera;
    }

    /**  
     * The contents of this class are directly from the lab materials provided by Dr Steve Maddock. 
     * This code is not my own work.
     * @param e the key event
     * 
     * Additions to the code inlude the ability to toggle the spotlight on and off when the 'L' key is pressed.
     */

    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_L) {
            spotOn = !spotOn;
            return;
        }

        if (keyCode == KeyEvent.VK_K) {
            if (spotOn) {
                dim = !dim;
                return;
            }
        }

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
