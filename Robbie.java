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

public class Robbie extends JFrame {
    private static final int WIDTH = 1024;
    private static final int HEIGHT = 768;
    private static final Dimension dimension = new Dimension(WIDTH, HEIGHT);
    
    //private Robbie_GLEventListener glEventListener;
    private GLCanvas canvas;
    private final FPSAnimator animator; 

    public static void main(String[] args) {
        Robbie b1 = new Robbie("Robbie");
        b1.getContentPane().setPreferredSize(dimension);
        b1.pack();
        b1.setVisible(true);
    }

    public Robbie(String title) {
        super(title);
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        setLayout(new BorderLayout());

        //glEventListener = new Robbie_GLEventListener();
        canvas = new GLCanvas();
        //canvas.addGLEventListener(glEventListener);
        //canvas.addKeyListener(glEventListener);
        //canvas.addMouseMotionListener(glEventListener);
        // canvas.addMouseWheelListener(glEventListener); //maybe for zooming in and out to get a better look at objects, for later if time
        //canvas.addMouseListener(glEventListener);

        //getContentPane().add(canvas, BorderLayout.CENTER);

        animator = new FPSAnimator(canvas, 60);
        animator.start();
    }
}
    