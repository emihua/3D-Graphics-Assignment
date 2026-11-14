/**
 * Main class for COM3503 assignment
 * @author Emily Huang
 * @version 1.0 (02/11/2026)
 */

import java.awt.*;
import java.awt.event.*;
import javax.swing.JFrame;
import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.util.FPSAnimator;

import input.*;

public class Robbie extends JFrame {

    private static final int WIDTH = 1024;
    private static final int HEIGHT = 768;
    private static final Dimension dimension = new Dimension(WIDTH, HEIGHT);
    
    private GLCanvas canvas;
    private final Robbie_GLEventListener glEventListener;
    private final FPSAnimator animator; 

    public static void main(String[] args) {
        Robbie b1 = new Robbie("Robbie");
        b1.getContentPane().setPreferredSize(dimension);
        b1.pack();
        b1.setVisible(true);    
        b1.canvas.requestFocusInWindow();
    }

    public Robbie(String title) {
        super(title);
        GLCapabilities glcapabilities = new GLCapabilities(GLProfile.get(GLProfile.GL3));
        glcapabilities.setDepthBits(24); // to avoid z fighting, it keeps defaulting to 16 on my pc
        canvas = new GLCanvas(glcapabilities);
        Camera camera = new Camera(Camera.DEFAULT_POSITION, Camera.DEFAULT_TARGET, Camera.DEFAULT_UP);
        
        glEventListener = new Robbie_GLEventListener(camera);
        canvas.addGLEventListener(glEventListener);
        canvas.addMouseMotionListener(new MyMouseInput(camera));
        canvas.addKeyListener(new MyKeyboardInput(camera));

        getContentPane().add(canvas, BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                animator.stop();
                remove(canvas);
                dispose();
                System.exit(0);
            }
        });

        animator = new FPSAnimator(canvas, 60);
        animator.start();
    }
}
    