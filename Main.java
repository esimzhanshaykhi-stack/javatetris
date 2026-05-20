import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

// 1. Фигуралардың пішіні мен түсін анықтайтын класс
enum Tetramino {
    I(new int[][]{{1, 1, 1, 1}}, Color.CYAN),
    J(new int[][]{{1, 0, 0}, {1, 1, 1}}, Color.BLUE),
    L(new int[][]{{0, 0, 1}, {1, 1, 1}}, Color.ORANGE),
    O(new int[][]{{1, 1}, {1, 1}}, Color.YELLOW),
    S(new int[][]{{0, 1, 1}, {1, 1, 0}}, Color.GREEN),
    T(new int[][]{{0, 1, 0}, {1, 1, 1}}, Color.MAGENTA),
    Z(new int[][]{{1, 1, 0}, {0, 1, 1}}, Color.RED);

    public final int[][] coords;
    public final Color color;

    Tetramino(int[][] coords, Color color) {
        this.coords = coords;
        this.color = color;
    }
}

// 2. Ойын алаңы және логикасы орналасқан класс
class TetrisGame extends JPanel implements ActionListener {
    private final int BOARD_WIDTH = 10;
    private final int BOARD_HEIGHT = 20;
    private final int CELL_SIZE = 30; // Әр шаршының өлшемі (пиксельмен)
    
    private Timer timer;
    private Color[][] board;
    
    private int[][] currentPiece;
    private Color currentPieceColor;
    private int pieceX, pieceY;
    private int score = 0;

    public TetrisGame() {
        setPreferredSize(new Dimension(BOARD_WIDTH * CELL_SIZE, BOARD_HEIGHT * CELL_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);
        
        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        initGame();
        
        // Пернетақта батырмаларын тыңдау
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> move(-1, 0);  // Солға жылжыту
                    case KeyEvent.VK_RIGHT -> move(1, 0);  // Оңға жылжыту
                    case KeyEvent.VK_DOWN -> move(0, 1);   // Төмен тездету
                    case KeyEvent.VK_UP -> rotatePiece();  // Фигураны бұру
                }
                repaint();
            }
        });
    }

    private void initGame() {
        spawnPiece();
        timer = new Timer(500, this); // Әр 500 миллисекунд сайын фигура төмен түседі
        timer.start();
    }

    // Жаңа фигура шығару
    private void spawnPiece() {
        Tetramino piece = Tetramino.values()[new Random().nextInt(Tetramino.values().length)];
        currentPiece = piece.coords;
        currentPieceColor = piece.color;
        pieceX = BOARD_WIDTH / 2 - currentPiece[0].length / 2;
        pieceY = 0;

        // Егер жаңа фигура шығатын орын болмаса — ойын аяқталды
        if (!canMove(currentPiece, pieceX, pieceY)) {
            timer.stop();
            JOptionPane.showMessageDialog(this, "Ойын аяқталды! Сіздің ұпайыңыз: " + score, "Game Over", JOptionPane.INFORMATION_MESSAGE);
            resetGame();
        }
    }

    // Ойынды қайтадан бастау
    private void resetGame() {
        board = new Color[BOARD_HEIGHT][BOARD_WIDTH];
        score = 0;
        spawnPiece();
        timer.start();
    }

    // Фигураның қозғала алатынын тексеру
    private boolean canMove(int[][] piece, int nextX, int nextY) {
        for (int r = 0; r < piece.length; r++) {
            for (int c = 0; c < piece[r].length; c++) {
                if (piece[r][c] != 0) {
                    int targetX = nextX + c;
                    int targetY = nextY + r;
                    if (targetX < 0 || targetX >= BOARD_WIDTH || targetY >= BOARD_HEIGHT) return false;
                    if (targetY >= 0 && board[targetY][targetX] != null) return false;
                }
            }
        }
        return true;
    }

    // Фигураны жылжыту
    private void move(int dx, int dy) {
        if (canMove(currentPiece, pieceX + dx, pieceY + dy)) {
            pieceX += dx;
            pieceY += dy;
        } else if (dy > 0) {
            freezePiece(); // Фигура астына тисе, оны тұрақтандыру
            clearLines();  // Толыққан қатарларды жою
            spawnPiece();  // Жаңа фигура шығару
        }
    }

    // Фигураны түскен орнына бекіту
    private void freezePiece() {
        for (int r = 0; r < currentPiece.length; r++) {
            for (int c = 0; c < currentPiece[r].length; c++) {
                if (currentPiece[r][c] != 0 && pieceY + r >= 0) {
                    board[pieceY + r][pieceX + c] = currentPieceColor;
                }
            }
        }
    }

    // Фигураны 90 градусқа бұру (Матрицаны айналдыру)
    private void rotatePiece() {
        int[][] rotated = new int[currentPiece[0].length][currentPiece.length];
        for (int r = 0; r < currentPiece.length; r++) {
            for (int c = 0; c < currentPiece[r].length; c++) {
                rotated[c][currentPiece.length - 1 - r] = currentPiece[r][c];
            }
        }
        if (canMove(rotated, pieceX, pieceY)) {
            currentPiece = rotated;
        }
    }

    // Толық жиналған қатарларды өшіру және ұпай қосу
    private void clearLines() {
        for (int r = BOARD_HEIGHT - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < BOARD_WIDTH; c++) {
                if (board[r][c] == null) {
                    full = false;
                    break;
                }
            }
            if (full) {
                for (int row = r; row > 0; row--) {
                    board[row] = board[row - 1].clone();
                }
                board[0] = new Color[BOARD_WIDTH];
                score += 100; // Әр қатар үшін 100 ұпай
                r++; 
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move(0, 1); // Таймер сайын автоматты түрде 1 ұяшық төмен түседі
        repaint();
    }

    // Графиканы экранға салу
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Тұрақталған блоктарды салу
        for (int r = 0; r < BOARD_HEIGHT; r++) {
            for (int c = 0; c < BOARD_WIDTH; c++) {
                if (board[r][c] != null) {
                    g.setColor(board[r][c]);
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
                }
            }
        }

        // Қазір құлап бара жатқан фигураны салу
        if (currentPiece != null) {
            g.setColor(currentPieceColor);
            for (int r = 0; r < currentPiece.length; r++) {
                for (int c = 0; c < currentPiece[r].length; c++) {
                    if (currentPiece[r][c] != 0) {
                        g.fillRect((pieceX + c) * CELL_SIZE, (pieceY + r) * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
                    }
                }
            }
        }

        // Экранға ұпай санын шығару
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 15, 25);
    }
}

// 3. Бағдарламаны іске қосатын негізгі класс
public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Java Tetris");
        TetrisGame game = new TetrisGame();
        
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Терезені экранның ортасына шығарады
        frame.setResizable(false);         // Терезе өлшемін өзгертуді бұғаттайды
        frame.setVisible(true);            // Терезені көрсетеді
    }
}
