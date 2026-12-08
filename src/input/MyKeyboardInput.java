package input;

import java.awt.event.*;

public class MyKeyboardInput extends KeyAdapter {
    private Camera camera;
    public static boolean spotOn = true;
    public static boolean dim = false;
    public static boolean worldOn = true;
    public static boolean robotStart = false;
    public static boolean robotReset = false;
    public static boolean robotPaused = false;

    public MyKeyboardInput(Camera camera) {
        this.camera = camera;
    }

    /**  
     * TAKEN FROM TUTORIAL MATERIALS
     * This code is not my own work.
     * @param e the key event
     * 
     * Additions have been commented:
     * - ability to toggle the spotlight on and off with 'L' key
     * - ability to dim the spotlight with the 'K' key when spotlight is on
     * - ability to start robot animation with 'O' key
     * - ability to pause robot animation with 'P' key
     * - ability to reset robot animaiton with 'R' key
     * - ability to toggle world illumination with 'G' key
     */

    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        // Additional key events: 
        if (keyCode == KeyEvent.VK_L) {
            spotOn = !spotOn;
            return;
        }

        if (keyCode == KeyEvent.VK_P) {
            robotPaused = !robotPaused;
            return;
        }

        if (keyCode == KeyEvent.VK_G) {
            worldOn = !worldOn;
            return;
        }

        if (keyCode == KeyEvent.VK_K) {
            if (spotOn) {
                dim = !dim;
                return;
            }
        }

        if (keyCode == KeyEvent.VK_R) {
            robotReset = true;
            return;
        }

        if (keyCode == KeyEvent.VK_O) {
            if (!robotStart) {
                robotStart = true;
            }
            return;
        }
        // End of additional key events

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