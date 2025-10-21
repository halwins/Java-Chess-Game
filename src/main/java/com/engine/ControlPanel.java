package com.engine;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import com.ChessGame;
import com.UI.Board;

/**
 * ControlPanel — thanh điều khiển cho game Chess.
 * Bao gồm các nút: Home, Reset, Undo và nhãn trạng thái người chơi.
 * Thiết kế phong cách hiện đại, nhẹ nhàng (Light Theme).
 */
public class ControlPanel extends JPanel {

    // ---------------------------------------------------------------
    // 🎨 Màu sắc và font chữ
    // ---------------------------------------------------------------
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color BUTTON_BG = Color.decode("#E0E0E0");
    private static final Color BUTTON_FG = Color.decode("#333333");
    private static final Color ACCENT_COLOR = Color.decode("#3478F6");
    private static final Color BORDER_COLOR = Color.decode("#DADADA");
    private static final Color TEXT_DEFAULT = Color.decode("#333333");
    private static final Font FONT_STATUS = new Font("Segoe UI Semibold", Font.BOLD, 18);

    private static final int ICON_BTN_SIZE = 40;

    // ---------------------------------------------------------------
    // 🧩 Thành phần
    // ---------------------------------------------------------------
    private final JButton homeButton;
    private final JButton resetButton;
    private final JButton undoButton;
    private final JLabel statusLabel;

    // ---------------------------------------------------------------
    // ⚙️ Khởi tạo
    // ---------------------------------------------------------------
    public ControlPanel(GameController controller, Board board, JFrame parentFrame) {
        setLayout(new BorderLayout(20, 0));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(12, 20, 12, 20));

        // ===== Status Label (trái) =====
        statusLabel = new JLabel("White's turn", SwingConstants.LEFT);
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(TEXT_DEFAULT);
        add(statusLabel, BorderLayout.WEST);

        // ===== Button Panel (phải) =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        homeButton = createIconButton("⌂", ACCENT_COLOR, Color.WHITE, "Main Menu");
        resetButton = createIconButton("⟲", BUTTON_BG, BUTTON_FG, "Reset Game");
        undoButton = createIconButton("↶", BUTTON_BG, BUTTON_FG, "Undo Move");

        // --- Sự kiện ---
        homeButton.addActionListener(e -> {
            if (confirm(parentFrame, "Return to main menu? Current game will be lost.")) {
                parentFrame.dispose();
                ChessGame.showMainMenu(null);
            }
        });

        resetButton.addActionListener(e -> {
            if (confirm(parentFrame, "Reset the game? All progress will be lost.")) {
                controller.resetGame();
                board.repaint();
                updateStatus(controller);
            }
        });

        undoButton.addActionListener(e -> {
            if (controller.canUndo()) {
                controller.undoLastMove();
                controller.undoLastMove(); // Undo cả nước AI
                board.repaint();
                updateStatus(controller);
            } else {
                showInfo(parentFrame, "No moves to undo!");
            }
        });

        buttonPanel.add(undoButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(homeButton);
        add(buttonPanel, BorderLayout.EAST);

        // Viền nhẹ phía trên để tách khỏi bàn cờ
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
    }

    // ---------------------------------------------------------------
    // 🎛️ Tạo nút biểu tượng tròn (bo góc, hover mượt)
    // ---------------------------------------------------------------
    private JButton createIconButton(String iconText, Color baseBG, Color baseFG, String tooltip) {
        JButton button = new JButton(iconText);
        button.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        button.setForeground(baseFG);
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(ICON_BTN_SIZE, ICON_BTN_SIZE));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        // Tạo hiệu ứng hover thủ công
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.repaint(); }
            public void mouseExited(MouseEvent e) { button.repaint(); }
            public void mousePressed(MouseEvent e) { button.repaint(); }
            public void mouseReleased(MouseEvent e) { button.repaint(); }
        });

        // Custom UI
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                JButton btn = (JButton) c;
                Color bg = baseBG;

                if (btn.isEnabled()) {
                    if (btn.getModel().isPressed()) {
                        bg = baseBG.darker();
                    } else if (btn.getModel().isRollover()) {
                        bg = mixColor(baseBG, Color.WHITE, 0.3f); // hiệu ứng sáng hơn 30%
                    }
                } else {
                    bg = baseBG.darker();
                }

                g2.setColor(bg);
                g2.fillOval(0, 0, ICON_BTN_SIZE, ICON_BTN_SIZE);

                g2.setFont(btn.getFont());
                g2.setColor(btn.getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (ICON_BTN_SIZE - fm.stringWidth(btn.getText())) / 2;
                int textY = (ICON_BTN_SIZE + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(btn.getText(), textX, textY);

                g2.dispose();
            }
        });

        return button;
    }

    /**
     * Hòa trộn 2 màu theo tỉ lệ alpha.
     */
    private Color mixColor(Color c1, Color c2, float ratio) {
        float r = c1.getRed() + (c2.getRed() - c1.getRed()) * ratio;
        float g = c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio;
        float b = c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio;
        return new Color((int) r, (int) g, (int) b);
    }

    // ---------------------------------------------------------------
    // 🧠 Hộp thoại xác nhận & thông báo
    // ---------------------------------------------------------------
    private boolean confirm(JFrame parent, String message) {
        return JOptionPane.showConfirmDialog(
                parent,
                message,
                "Confirm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    private void showInfo(JFrame parent, String message) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                "Information",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------------------------------------------------------
    // ♟️ Cập nhật trạng thái trò chơi
    // ---------------------------------------------------------------
    public void updateStatus(GameController controller) {
        String status = controller.getGameStatus();
        statusLabel.setText(status);

        undoButton.setEnabled(controller.canUndo() && !controller.isGameOver());

        // Thay đổi màu chữ theo trạng thái
        String lower = status.toLowerCase();
        if (lower.contains("checkmate")) {
            statusLabel.setForeground(Color.decode("#DC2626")); // Đỏ
        } else if (lower.contains("check")) {
            statusLabel.setForeground(Color.decode("#F59E0B")); // Vàng
        } else if (lower.contains("stalemate")) {
            statusLabel.setForeground(Color.decode("#2563EB")); // Xanh dương
        } else if (lower.contains("black")) {
            statusLabel.setForeground(Color.decode("#000000")); // Đen
        } else {
            statusLabel.setForeground(TEXT_DEFAULT); // Trắng
        }
    }
}
