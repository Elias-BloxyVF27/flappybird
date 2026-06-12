import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {
     int boardWhidth = 360; // dimensões em pixels
     int boardHeight = 640;

     JFrame frame = new JFrame("flappy Bird");
    // frame.setVisible(true);
     frame.setSize(boardWhidth, boardHeight);
     frame.setLocationRelativeTo(null);
     frame.setResizable(false);
     frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

     FlappyBird flappyBird = new FlappyBird(); //criando instancia
     frame.add(flappyBird);
     frame.pack();
     flappyBird.requestFocus();
     frame.setVisible(true);

    }
}
