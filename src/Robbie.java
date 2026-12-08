/**
 * Main class for COM3503 assignment
 * Template takenfrom tutorial materials. 
 * Any additions have been marked with comments.
 */

import java.awt.*;
import java.awt.event.*;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.BoxLayout;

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
        glcapabilities.setDepthBits(24); // to avoid z fighting as it keeps defaulting to 16 on my pc
        canvas = new GLCanvas(glcapabilities);

        // added control panel 
        JButton startButton = new JButton("Start (O)");
        JButton pauseButton = new JButton("Pause / resume (P)");
        JButton resetButton = new JButton("Reset (R)");
        JButton worldButton = new JButton("World light on / off (G)");
        JButton spotButton  = new JButton("Spotlight on / off (L)");
        JButton dimButton   = new JButton("Dim spotlight (K)");

        startButton.addActionListener(e -> MyKeyboardInput.robotStart = true);
        pauseButton.addActionListener(e -> MyKeyboardInput.robotPaused = !MyKeyboardInput.robotPaused);
        resetButton.addActionListener(e -> { MyKeyboardInput.robotReset = true; MyKeyboardInput.robotPaused = false; });
        worldButton.addActionListener(e -> MyKeyboardInput.worldOn = !MyKeyboardInput.worldOn);
        spotButton.addActionListener(e -> MyKeyboardInput.spotOn = !MyKeyboardInput.spotOn);
        dimButton.addActionListener(e -> MyKeyboardInput.dim = !MyKeyboardInput.dim);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.PAGE_AXIS));

        JLabel robotLabel = new JLabel("Robot:");
        robotLabel.setForeground(Color.WHITE);
        JLabel lightLabel = new JLabel("Lighting:");
        lightLabel.setForeground(Color.WHITE);

        JPanel robotRow = new JPanel();
        robotRow.add(robotLabel);
        robotRow.add(startButton);
        robotRow.add(pauseButton);
        robotRow.add(resetButton);
        p.add(robotRow);

        JPanel lightRow = new JPanel();
        lightRow.add(lightLabel);
        lightRow.add(worldButton);
        lightRow.add(spotButton);
        lightRow.add(dimButton);
        p.add(lightRow);

        Color panelColour = new Color(40, 44, 52);
        p.setBackground(panelColour);
        robotRow.setBackground(panelColour);
        lightRow.setBackground(panelColour);

        for (JButton b : new JButton[] {startButton, pauseButton, resetButton, worldButton, spotButton, dimButton}) {
            b.setFocusable(false);
            b.setBackground(new Color(90, 140, 90));
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setBorderPainted(false);
        }

        JPanel helpPanel = new JPanel();
        helpPanel.setLayout(new BoxLayout(helpPanel, BoxLayout.PAGE_AXIS));
        helpPanel.setBackground(panelColour);

        String[] lines = {
            "Movement & Camera:",
            "- (W) forward / (S) back",
            "- (A) left / (D) right",
            "- (Q) up / (E) down",
            "- Left click + drag: position camera"
        };
        for (String line : lines) {
            JLabel label = new JLabel(line);
            label.setForeground(Color.WHITE);
            helpPanel.add(label);
        }

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(panelColour);
        bottom.add(helpPanel, BorderLayout.WEST);
        bottom.add(p, BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);

        // end of additions for UI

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
    