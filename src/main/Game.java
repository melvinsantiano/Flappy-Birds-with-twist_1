import javax.swing.*;

 public class Game {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird with Twist");
        GamePanel panel = new GamePanel();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);     
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
    }
}
