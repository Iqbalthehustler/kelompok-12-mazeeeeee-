import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.border.EmptyBorder;

public class HomeScreenPanel extends JPanel {

    // Konstanta Warna
    private static final Color BG_COLOR = Color.decode("#1C2852"); // Deep Navy Blue
    private static final Color PRIMARY_ACCENT = Color.decode("#FF6F00"); // Vibrant Orange
    private static final Color TEXT_COLOR = Color.decode("#ECF0F1"); // Light Gray
    private static final Color SECONDARY_ACCENT = Color.decode("#3498DB"); // Sky Blue

    public HomeScreenPanel(ActionListener startListener) {
        setLayout(new BorderLayout(0, 40));
        setBackground(BG_COLOR);
        setBorder(new EmptyBorder(50, 50, 50, 50));

        // --- 1. Header ---
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_COLOR);

        JLabel title = new JLabel("VISUALISASI ALGORITMA MAZE SOLVER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(PRIMARY_ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(title);

        headerPanel.add(Box.createVerticalStrut(10));

        JLabel subtitle = new JLabel("Perbandingan Efisiensi BFS, DFS, Dijkstra, dan A*");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitle.setForeground(TEXT_COLOR.darker());
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Konten Tengah ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(BG_COLOR);

        JTextArea description = new JTextArea(
                "Aplikasi ini mendemonstrasikan perbandingan antara empat algoritma pencarian jalur pada graf berbobot:\n" +
                        "1. BFS (Blue): Unweighted, tidak optimal pada graf berbobot.\n" +
                        "2. DFS (Reddish Orange): Unweighted, eksplorasi mendalam.\n" +
                        "3. Dijkstra (Green): Optimal, menemukan jalur terpendek berbobot.\n" +
                        "4. A* (Yellow): Optimal dan heuristik (paling cepat)."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(TEXT_COLOR);
        description.setBackground(BG_COLOR);
        description.setEditable(false);
        description.setBorder(new EmptyBorder(30, 0, 30, 0));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(description);

        JButton startButton = new JButton("MULAI VISUALISASI");
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 22));
        startButton.setForeground(BG_COLOR);
        startButton.setBackground(PRIMARY_ACCENT);
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(new Dimension(380, 65));
        startButton.setMaximumSize(new Dimension(380, 65));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton.addActionListener(startListener);

        centerPanel.add(startButton);

        add(centerPanel, BorderLayout.CENTER);


        // --- 3. Footer ---
        JLabel footer = new JLabel("FP Algoritma dan Struktur Data | Kelompok 12");
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        footer.setForeground(SECONDARY_ACCENT);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(BG_COLOR);
        footerPanel.add(footer);

        add(footerPanel, BorderLayout.SOUTH);
    }
}