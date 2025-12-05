import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class TetrisGame extends JPanel implements ActionListener, KeyListener {
    private final int BOARD_WIDTH = 10;
    private final int BOARD_HEIGHT = 20;
    private final int BLOCK_SIZE = 30;
    private Timer timer;
    private boolean playing = false;
    private int score = 0;
    private int level = 1;
    private Color[][] board;
    private Piece currentPiece;
    private Random random;
    
    // Definición de las piezas de Tetris
    private final int[][][] SHAPES = {
        {{1,1,1,1}}, // I
        {{1,1},{1,1}}, // O
        {{0,1,0},{1,1,1}}, // T
        {{1,0,0},{1,1,1}}, // L
        {{0,0,1},{1,1,1}}, // J
        {{0,1,1},{1,1,0}}, // S
        {{1,1,0},{0,1,1}}  // Z
    };
    
    private final Color[] COLORS = {
        Color.CYAN, Color.YELLOW, Color.MAGENTA,
        Color.ORANGE, Color.BLUE, Color.GREEN, Color.RED
    };
    
    class Piece {
        int[][] shape;
        Color color;
        int x, y;
        
        Piece() {
            int type = random.nextInt(SHAPES.length);
            shape = SHAPES[type];
            color = COLORS[type];
            x = BOARD_WIDTH / 2 - shape[0].length / 2;
            y = 0;
        }
        
        void rotate() {
            int[][] rotated = new int[shape[0].length][shape.length];
            for (int i = 0; i < shape.length; i++) {
                for (int j = 0; j < shape[0].length; j++) {
                    rotated[j][shape.length - 1 - i] = shape[i][j];
                }
            }
            
            int oldX = x;
            if (x + rotated[0].length > BOARD_WIDTH) {
                x = BOARD_WIDTH - rotated[0].length;
            }
            
            if (!collision(x, y, rotated)) {
                shape = rotated;
            } else {
                x = oldX;
            }
        }
    }
    
    public TetrisGame() {
        random = new Random();
        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        this.setPreferredSize(new Dimension(BLOCK_SIZE * BOARD_WIDTH + 200, BLOCK_SIZE * BOARD_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);
        startGame();
    }
    
    public void startGame() {
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                board[i][j] = null;
            }
        }
        score = 0;
        level = 1;
        playing = true;
        currentPiece = new Piece();
        timer = new Timer(500, this);
        timer.start();
    }
    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Dibujar tablero
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (board[i][j] != null) {
                    g.setColor(board[i][j]);
                    g.fillRect(j * BLOCK_SIZE, i * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);
                    g.setColor(Color.BLACK);
                    g.drawRect(j * BLOCK_SIZE, i * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);
                }
            }
        }
        
        // Dibujar pieza actual
        if (playing && currentPiece != null) {
            g.setColor(currentPiece.color);
            for (int i = 0; i < currentPiece.shape.length; i++) {
                for (int j = 0; j < currentPiece.shape[0].length; j++) {
                    if (currentPiece.shape[i][j] == 1) {
                        int x = (currentPiece.x + j) * BLOCK_SIZE;
                        int y = (currentPiece.y + i) * BLOCK_SIZE;
                        g.fillRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
                        g.setColor(Color.BLACK);
                        g.drawRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
                        g.setColor(currentPiece.color);
                    }
                }
            }
        }
        
        // Dibujar cuadrícula
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= BOARD_HEIGHT; i++) {
            g.drawLine(0, i * BLOCK_SIZE, BOARD_WIDTH * BLOCK_SIZE, i * BLOCK_SIZE);
        }
        for (int j = 0; j <= BOARD_WIDTH; j++) {
            g.drawLine(j * BLOCK_SIZE, 0, j * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE);
        }
        
        // Panel de información
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        int infoX = BOARD_WIDTH * BLOCK_SIZE + 20;
        g.drawString("TETRIS", infoX, 50);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("Puntos: " + score, infoX, 100);
        g.drawString("Nivel: " + level, infoX, 130);
        g.drawString("", infoX, 180);
        g.drawString("Controles:", infoX, 200);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("← → : Mover", infoX, 230);
        g.drawString("↓ : Bajar rápido", infoX, 250);
        g.drawString("↑ : Rotar", infoX, 270);
        g.drawString("ESPACIO: Caída", infoX, 290);
        g.drawString("P: Pausa", infoX, 310);
        
        if (!playing) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE);
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            FontMetrics fm = getFontMetrics(g.getFont());
            g.drawString("GAME OVER", (BOARD_WIDTH * BLOCK_SIZE - fm.stringWidth("GAME OVER")) / 2, BOARD_HEIGHT * BLOCK_SIZE / 2);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            fm = getFontMetrics(g.getFont());
            g.setColor(Color.WHITE);
            g.drawString("Presiona R para reiniciar", (BOARD_WIDTH * BLOCK_SIZE - fm.stringWidth("Presiona R para reiniciar")) / 2, BOARD_HEIGHT * BLOCK_SIZE / 2 + 40);
        }
    }
    
    public boolean collision(int x, int y, int[][] shape) {
        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[0].length; j++) {
                if (shape[i][j] == 1) {
                    int boardX = x + j;
                    int boardY = y + i;
                    if (boardX < 0 || boardX >= BOARD_WIDTH || boardY >= BOARD_HEIGHT) {
                        return true;
                    }
                    if (boardY >= 0 && board[boardY][boardX] != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public void moveDown() {
        if (!collision(currentPiece.x, currentPiece.y + 1, currentPiece.shape)) {
            currentPiece.y++;
        } else {
            lockPiece();
            clearLines();
            currentPiece = new Piece();
            if (collision(currentPiece.x, currentPiece.y, currentPiece.shape)) {
                playing = false;
                timer.stop();
            }
        }
    }
    
    public void lockPiece() {
        for (int i = 0; i < currentPiece.shape.length; i++) {
            for (int j = 0; j < currentPiece.shape[0].length; j++) {
                if (currentPiece.shape[i][j] == 1) {
                    int boardY = currentPiece.y + i;
                    int boardX = currentPiece.x + j;
                    if (boardY >= 0) {
                        board[boardY][boardX] = currentPiece.color;
                    }
                }
            }
        }
    }
    
    public void clearLines() {
        int linesCleared = 0;
        for (int i = BOARD_HEIGHT - 1; i >= 0; i--) {
            boolean full = true;
            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (board[i][j] == null) {
                    full = false;
                    break;
                }
            }
            if (full) {
                linesCleared++;
                for (int k = i; k > 0; k--) {
                    board[k] = board[k - 1].clone();
                }
                board[0] = new Color[BOARD_WIDTH];
                i++;
            }
        }
        if (linesCleared > 0) {
            score += linesCleared * 100 * level;
            level = score / 1000 + 1;
            timer.setDelay(Math.max(100, 500 - level * 50));
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (playing) {
            moveDown();
            repaint();
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (!playing && e.getKeyCode() == KeyEvent.VK_R) {
            startGame();
            repaint();
            return;
        }
        
        if (!playing) return;
        
        switch(e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                if (!collision(currentPiece.x - 1, currentPiece.y, currentPiece.shape)) {
                    currentPiece.x--;
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (!collision(currentPiece.x + 1, currentPiece.y, currentPiece.shape)) {
                    currentPiece.x++;
                }
                break;
            case KeyEvent.VK_DOWN:
                moveDown();
                break;
            case KeyEvent.VK_UP:
                currentPiece.rotate();
                break;
            case KeyEvent.VK_SPACE:
                while (!collision(currentPiece.x, currentPiece.y + 1, currentPiece.shape)) {
                    currentPiece.y++;
                }
                moveDown();
                break;
            case KeyEvent.VK_P:
                if (timer.isRunning()) {
                    timer.stop();
                } else {
                    timer.start();
                }
                break;
        }
        repaint();
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Tetris");
        TetrisGame game = new TetrisGame();
        frame.add(game);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}