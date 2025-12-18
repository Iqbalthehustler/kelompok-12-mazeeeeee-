import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class
MainFrame extends JFrame {
    private static final int MAZE_ROWS = 60; // Ukuran Besar
    private static final int MAZE_COLS = 80; // Ukuran Besar
    private static final int ANIMATION_DELAY = 10; // Kecepatan Animasi

    // Konstanta Warna
    private static final Color CONTROL_BG = Color.decode("#1C2852");
    private static final Color TEXT_COLOR = Color.decode("#ECF0F1");

    // Warna Tombol RUN
    private static final Color BFS_BUTTON_COLOR = Color.decode("#154360");
    private static final Color DFS_BUTTON_COLOR = Color.decode("#78281F");
    private static final Color DIJKSTRA_BUTTON_COLOR = Color.decode("#145A32");
    private static final Color A_STAR_BUTTON_COLOR = Color.decode("#B7950B");
    private static final Color CLEAR_BUTTON_COLOR = Color.decode("#566573");

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private Maze maze;
    private MazePanel mazePanel;

    public MainFrame() {
        super("Visualisasi Algoritma Maze Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        HomeScreenPanel homeScreen = new HomeScreenPanel(this::startMazeVisualization);
        cardPanel.add(homeScreen, "Home");

        add(cardPanel);

        cardLayout.show(cardPanel, "Home");
        setPreferredSize(new Dimension(800, 600));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startMazeVisualization(ActionEvent e) {
        maze = new Maze(MAZE_ROWS, MAZE_COLS);
        maze.solveBFS();
        maze.solveDFS();
        maze.solveDijkstra();
        maze.solveAStar();

        mazePanel = new MazePanel(maze);
        AnimationManager animator = new AnimationManager(maze, mazePanel, ANIMATION_DELAY);

        JPanel mazeInterface = createMazeInterface(animator);

        JPanel mazePanelContainer = new JPanel(new BorderLayout());
        mazePanelContainer.add(mazeInterface, BorderLayout.NORTH);
        mazePanelContainer.add(mazePanel, BorderLayout.CENTER);

        cardPanel.add(mazePanelContainer, "Maze");

        cardLayout.show(cardPanel, "Maze");
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createMazeInterface(AnimationManager animator) {
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(CONTROL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        // Padding horizontal lebih kecil
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;

        // --- 1. RUN Controls ---
        JToggleButton animateBFS = new JToggleButton("Run BFS");
        JToggleButton animateDFS = new JToggleButton("Run DFS");
        JToggleButton animateDijkstra = new JToggleButton("Run Dijkstra");
        JToggleButton animateAStar = new JToggleButton("Run A*");

        // Gaya Tombol RUN
        animateBFS.setBackground(BFS_BUTTON_COLOR); animateBFS.setForeground(TEXT_COLOR);
        animateDFS.setBackground(DFS_BUTTON_COLOR); animateDFS.setForeground(TEXT_COLOR);
        animateDijkstra.setBackground(DIJKSTRA_BUTTON_COLOR); animateDijkstra.setForeground(TEXT_COLOR);
        animateAStar.setBackground(A_STAR_BUTTON_COLOR); animateAStar.setForeground(TEXT_COLOR);

        animateBFS.setBorderPainted(false); animateBFS.setOpaque(true);
        animateDFS.setBorderPainted(false); animateDFS.setOpaque(true);
        animateDijkstra.setBorderPainted(false); animateDijkstra.setOpaque(true);
        animateAStar.setBorderPainted(false); animateAStar.setOpaque(true);

        ButtonGroup runGroup = new ButtonGroup();
        runGroup.add(animateBFS); runGroup.add(animateDFS); runGroup.add(animateDijkstra); runGroup.add(animateAStar);

        JLabel runLabel = new JLabel("RUN:"); runLabel.setForeground(TEXT_COLOR); runLabel.setFont(new Font("Arial", Font.BOLD, 12));

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.weightx = 0; controlPanel.add(runLabel, gbc);

        // Bobot tombol Run yang lebih kecil
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.1; controlPanel.add(animateBFS, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.1; controlPanel.add(animateDFS, gbc);
        gbc.gridx = 3; gbc.gridy = 0; gbc.weightx = 0.1; controlPanel.add(animateDijkstra, gbc);
        gbc.gridx = 4; gbc.gridy = 0; gbc.weightx = 0.1; controlPanel.add(animateAStar, gbc);


        // --- 2. TRACKING Controls ---
        JCheckBox showBFS = new JCheckBox("BFS");
        JCheckBox showDFS = new JCheckBox("DFS");
        JCheckBox showDijkstra = new JCheckBox("Dijkstra");
        JCheckBox showAStar = new JCheckBox("A*");
        JButton clearButton = new JButton("Clear Track");

        showBFS.setBackground(CONTROL_BG); showBFS.setForeground(TEXT_COLOR);
        showDFS.setBackground(CONTROL_BG); showDFS.setForeground(TEXT_COLOR);
        showDijkstra.setBackground(CONTROL_BG); showDijkstra.setForeground(TEXT_COLOR);
        showAStar.setBackground(CONTROL_BG); showAStar.setForeground(TEXT_COLOR);

        clearButton.setBackground(CLEAR_BUTTON_COLOR);
        clearButton.setForeground(TEXT_COLOR);
        clearButton.setBorderPainted(false); clearButton.setOpaque(true);

        JLabel trackLabel = new JLabel("TRACKING:"); trackLabel.setForeground(TEXT_COLOR); trackLabel.setFont(new Font("Arial", Font.BOLD, 12));

        // Pengaturan Layout Tracking yang lebih rapat
        gbc.gridx = 5; gbc.gridy = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 15, 5, 5); controlPanel.add(Box.createHorizontalStrut(10), gbc);

        gbc.gridx = 6; gbc.gridy = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 5, 5, 5); controlPanel.add(trackLabel, gbc);

        gbc.gridx = 7; gbc.gridy = 0; gbc.weightx = 0; controlPanel.add(showBFS, gbc);
        gbc.gridx = 8; gbc.gridy = 0; gbc.weightx = 0; controlPanel.add(showDFS, gbc);
        gbc.gridx = 9; gbc.gridy = 0; gbc.weightx = 0; controlPanel.add(showDijkstra, gbc);
        gbc.gridx = 10; gbc.gridy = 0; gbc.weightx = 0; controlPanel.add(showAStar, gbc);

        gbc.gridx = 11; gbc.gridy = 0; gbc.weightx = 0; controlPanel.add(clearButton, gbc);

        // LISTENERS
        animateBFS.addActionListener((ActionEvent e) -> { if (animateBFS.isSelected()) { animator.start("BFS"); runGroup.setSelected(animateBFS.getModel(), true); } else { animator.stop(); } });
        animateDFS.addActionListener((ActionEvent e) -> { if (animateDFS.isSelected()) { animator.start("DFS"); runGroup.setSelected(animateDFS.getModel(), true); } else { animator.stop(); } });
        animateDijkstra.addActionListener((ActionEvent e) -> { if (animateDijkstra.isSelected()) { animator.start("DIJKSTRA"); runGroup.setSelected(animateDijkstra.getModel(), true); } else { animator.stop(); } });
        animateAStar.addActionListener((ActionEvent e) -> { if (animateAStar.isSelected()) { animator.start("ASTAR"); runGroup.setSelected(animateAStar.getModel(), true); } else { animator.stop(); } });

        showBFS.addActionListener((ActionEvent e) -> mazePanel.setShowStatus("BFS", showBFS.isSelected()));
        showDFS.addActionListener((ActionEvent e) -> mazePanel.setShowStatus("DFS", showDFS.isSelected()));
        showDijkstra.addActionListener((ActionEvent e) -> mazePanel.setShowStatus("DIJKSTRA", showDijkstra.isSelected()));
        showAStar.addActionListener((ActionEvent e) -> mazePanel.setShowStatus("ASTAR", showAStar.isSelected()));

        clearButton.addActionListener((ActionEvent e) -> {
            animator.stop();
            mazePanel.clearAllTracks();
            showBFS.setSelected(false); showDFS.setSelected(false);
            showDijkstra.setSelected(false); showAStar.setSelected(false);
            runGroup.clearSelection();
        });

        return controlPanel;
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(MainFrame::new);
    }
}