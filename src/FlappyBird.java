import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;


public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int boardWidth = 360; 
    int boardHeight = 640;


    //imagens
    Image backgroundImg;
    Image birdImg;
    Image toppipeImg;
    Image bottonpipeImg;

    //Bird
    int birdX = boardWidth/8;
    int birdY = boardHeight/2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img){
           this.img = img;
        }
    }


    //tubos(pipes)

    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64; // scala 1/6
    int pipeHeight = 512;

    class Pipe{
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;

        Pipe (Image img){
            this.img = img;
        }
    }

    // Game logico
     Bird bird;
     int velocidadeX = -4; // tava de quanto os tubos se movem é -4 pixels, simulando assim o movimento do pássaro
     int velocidadeY = 0;
     int gravidade = 1;
     
    ArrayList<Pipe> pipes;
    Random random = new Random();

     Timer gameLoop;
     Timer placePipesTimer;
     boolean gameOver = false;
     double score = 0;

    FlappyBird (){
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        //setBackground(Color.BLUE);
       setFocusable(true);
       addKeyListener(this);

        //carregar imagens
     
     backgroundImg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
     birdImg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
     toppipeImg = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
     bottonpipeImg = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();
    
     // bird
    bird = new Bird(birdImg);
    pipes = new ArrayList<Pipe>();

    //colocar temporizador de tubos
    placePipesTimer = new Timer(1500, new ActionListener(){
        @Override
        public void actionPerformed(ActionEvent e){
            PlacePipe();
        }
    });
   placePipesTimer.start();


    // tempo do game
    gameLoop = new Timer(1000/60, this); //1000/60  = 16.6
    gameLoop.start();

    }

    public void PlacePipe(){
        // (0-1) * pipeheight/2 -> (0-256)
        //128
        // 0 - 128 --> 1/4 pipeheight -> 3/4 pipeheight
        int randomPipeY = (int)(pipeY - pipeHeight/4 - Math.random()*(pipeHeight/2));
        int openingSpace = boardHeight/4;
        Pipe topPipe = new Pipe(toppipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);


        Pipe bottomPipe = new Pipe(bottonpipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }



    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        //background
        g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        
        //bird
        g.drawImage(birdImg, bird.x, bird.y, bird.width, bird.height, null);

        //pipe
        for (int i = 0; i < pipes.size(); i++){
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        //score
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if (gameOver){
            g.drawString("Game Over:" + String.valueOf((int)score), 10,35);
        }
        else {
            g.drawString( String.valueOf((int)score),10,25);
        }
    }


    public void move(){
        //bird
        velocidadeY += gravidade;
        bird.y += velocidadeY; 
        bird.y = Math.max(bird.y, 0);

        //pipes
        for(int i = 0; i < pipes.size(); i++){
        Pipe pipe = pipes.get(i);
        pipe.x += velocidadeX;

        if(!pipe.passed && bird.x > pipe.x + pipeWidth){
            pipe.passed = true;
            score += 0.5; //0,5 porque há 2 tubos! então 0,5 * 2 = 1, 1 para cada conjunto de tubos
        }

        if (collision(bird, pipe)){
            gameOver = true;
        }
        }

        if ( bird.y > boardHeight){
            gameOver = true;
        }
    }

    public boolean collision(Bird a, Pipe b){
        return a.x < b.x + b.width && //o canto superior esquerdo de a não alcança o canto superior direito de b
               a.x + a.width > b.x && //o canto superior direito de a passa pelo canto superior esquerdo de b
               a.y < b.y + b.height && //o canto superior esquerdo de a não alcança o canto inferior esquerdo de b
               a.y + a.height > b.y;  //o canto inferior esquerdo de a passa pelo canto superior esquerdo de b
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       move();
       repaint();
       if (gameOver){
        placePipesTimer.stop();
        gameLoop.stop();
       }
    }


    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_SPACE){
            velocidadeY = -9;
        }
        if(gameOver){
            //restart
            bird.y = birdY;
            velocidadeY = 0;
            pipes.clear();
            score = 0;
            gameOver = false;
            gameLoop.start();
            placePipesTimer.start();
        }
    }


    @Override
    public void keyTyped(KeyEvent e) {
       
    }

    @Override
    public void keyReleased(KeyEvent e) {
        
    }
}