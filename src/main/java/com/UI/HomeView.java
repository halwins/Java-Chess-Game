package com.UI;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.net.URL;

public class HomeView extends JPanel {

    // 🎨 PROFESSIONAL COLOR PALETTE
    private static final Color BACKGROUND_COLOR = Color.decode("#F8F9FA");
    private static final Color CARD_BACKGROUND = Color.decode("#FFFFFF");
    private static final Color PRIMARY_COLOR = Color.decode("#2563EB");
    private static final Color PRIMARY_HOVER_COLOR = Color.decode("#1D4ED8");
    private static final Color PRIMARY_PRESSED_COLOR = Color.decode("#1E40AF");
    private static final Color SECONDARY_COLOR = Color.decode("#F1F5F9");
    private static final Color SECONDARY_HOVER_COLOR = Color.decode("#E2E8F0");
    private static final Color TEXT_COLOR = Color.decode("#1E293B");
    private static final Color TEXT_SECONDARY = Color.decode("#64748B");
    private static final Color ACCENT_COLOR = Color.decode("#10B981");
    private static final Color DISABLED_TEXT_COLOR = Color.decode("#94A3B8");

    // 📐 UI CONSTANTS
    private static final int CORNER_RADIUS = 12;
    private static final int SHADOW_SIZE = 8;
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 56);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font START_BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 20);

    private JButton btnTwoPlayers, btnVsAI, btnStart;
    private JComboBox<String> difficultyBox;
    private JRadioButton whiteRadio, blackRadio;
    private JToggleButton musicToggle;

    private String selectedMode = "Two Players";
    private String selectedDifficulty = "Easy";
    private boolean playerPlaysWhite = true;
    private StartGameListener startGameListener;

    public interface StartGameListener {
        void onStartGame(boolean vsAI, String difficulty, boolean playerPlaysWhite);
    }

    public HomeView(StartGameListener listener) {
        this.startGameListener = listener;
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);

        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        mainContainer.setBackground(BACKGROUND_COLOR);
        mainContainer.setBorder(new EmptyBorder(40, 60, 40, 60));

        // ====== HEADER SECTION ======
        JPanel header = createHeader();
        mainContainer.add(header);
        mainContainer.add(Box.createVerticalStrut(40));

        // ====== MAIN CONTENT CARD ======
        JPanel mainCard = createMainCard();
        mainContainer.add(mainCard);

        add(Box.createVerticalGlue(), BorderLayout.NORTH);
        add(mainContainer, BorderLayout.CENTER);
        add(Box.createVerticalGlue(), BorderLayout.SOUTH);
        
        // Initialize music toggle state from MusicManager
        updateMusicToggleState();
    }

    /** Creates the header section with logo and title */
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(600, 150));

        JLabel logoLabel = createLogoLabel("/images/logo.png");
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(logoLabel);
        header.add(Box.createVerticalStrut(15));

        JLabel title = new JLabel("CHESS MASTER");
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);

        JLabel subtitle = new JLabel("Experience professional chess gameplay");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(subtitle);

        return header;
    }

    /** Creates the main card containing all controls */
    private JPanel createMainCard() {
        JPanel shadowWrapper = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int shadowOffset = 4;
                for (int i = SHADOW_SIZE; i > 0; i--) {
                    float alpha = (float) (SHADOW_SIZE - i) / (SHADOW_SIZE * 2);
                    g2.setColor(new Color(0, 0, 0, (int) (alpha * 30)));
                    g2.fillRoundRect(
                            shadowOffset + i, shadowOffset + i,
                            getWidth() - (i * 2) - shadowOffset * 2,
                            getHeight() - (i * 2) - shadowOffset * 2,
                            CORNER_RADIUS + i, CORNER_RADIUS + i
                    );
                }
                g2.dispose();
            }
        };
        shadowWrapper.setLayout(new BorderLayout());
        shadowWrapper.setOpaque(false);
        shadowWrapper.setMaximumSize(new Dimension(550, 500));
        shadowWrapper.setBorder(new EmptyBorder(SHADOW_SIZE, SHADOW_SIZE, SHADOW_SIZE * 2, SHADOW_SIZE));

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BACKGROUND);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(35, 40, 35, 40));

        JLabel modeLabel = createSectionLabel("GAME MODE");
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(modeLabel);
        card.add(Box.createVerticalStrut(12));

        JPanel modePanel = createModePanel();
        modePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(modePanel);
        card.add(Box.createVerticalStrut(25));

        card.add(createDivider());
        card.add(Box.createVerticalStrut(25));

        JPanel settingsPanel = createSettingsPanel();
        settingsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(settingsPanel);
        card.add(Box.createVerticalStrut(25));

        card.add(createDivider());
        card.add(Box.createVerticalStrut(25));

        // Music controls panel
        JPanel musicPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        musicPanel.setOpaque(false);
        musicPanel.setMaximumSize(new Dimension(450, 60));
        
        musicToggle = createMusicToggle();
        musicPanel.add(musicToggle);
        
        JButton volumeButton = createVolumeButton();
        musicPanel.add(volumeButton);
        
        musicPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(musicPanel);
        card.add(Box.createVerticalStrut(30));

        btnStart = createStartButton("START GAME");
        btnStart.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(btnStart);

        shadowWrapper.add(card);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(shadowWrapper);

        return centerPanel;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JSeparator createDivider() {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(new Color(0, 0, 0, 10));
        return separator;
    }

    /** Creates the game mode selection panel */
    private JPanel createModePanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(420, 48));

        btnTwoPlayers = createModeButton("Two Players");
        btnVsAI = createModeButton("Play vs AI");

        btnTwoPlayers.addActionListener(e -> setMode("Two Players"));
        btnVsAI.addActionListener(e -> setMode("Play vs AI"));

        highlightSelected(btnTwoPlayers, true);
        highlightSelected(btnVsAI, false);

        panel.add(btnTwoPlayers);
        panel.add(btnVsAI);

        return panel;
    }

    /** Creates a mode button with hover animation */
    private JButton createModeButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Color targetColor = selectedMode.equals(btn.getText())
                        ? PRIMARY_HOVER_COLOR
                        : SECONDARY_HOVER_COLOR;
                animateColorChange(btn, btn.getBackground(), targetColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boolean selected = selectedMode.equals(btn.getText());
                Color targetColor = selected ? PRIMARY_COLOR : SECONDARY_COLOR;
                animateColorChange(btn, btn.getBackground(), targetColor);
            }
        });

        return btn;
    }

    /** Smooth color transition animation for buttons */
    private void animateColorChange(AbstractButton btn, Color from, Color to) {
        Timer timer = new Timer(10, null);
        final int[] step = {0};
        final int steps = 15;

        timer.addActionListener(e -> {
            float ratio = (float) step[0] / steps;
            int r = (int) (from.getRed() + ratio * (to.getRed() - from.getRed()));
            int g = (int) (from.getGreen() + ratio * (to.getGreen() - from.getGreen()));
            int b = (int) (from.getBlue() + ratio * (to.getBlue() - from.getBlue()));

            btn.setBackground(new Color(r, g, b));
            btn.repaint();

            step[0]++;
            if (step[0] > steps) {
                timer.stop();
                btn.setBackground(to);
            }
        });
        timer.start();
    }

    /** Creates the settings section (difficulty & side color) */
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 0, 8, 15);

        JLabel diffLabel = createSettingLabel("Difficulty:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(diffLabel, gbc);

        difficultyBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        customizeCombo(difficultyBox);
        difficultyBox.setEnabled(false);
        difficultyBox.setPreferredSize(new Dimension(180, 38));
        difficultyBox.addActionListener(e -> selectedDifficulty = (String) difficultyBox.getSelectedItem());

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(difficultyBox, gbc);

        JLabel colorLabel = createSettingLabel("Your Side:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(colorLabel, gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        radioPanel.setOpaque(false);

        whiteRadio = createStyledRadio("White", true);
        blackRadio = createStyledRadio("Black", false);

        ButtonGroup group = new ButtonGroup();
        group.add(whiteRadio);
        group.add(blackRadio);

        whiteRadio.addActionListener(e -> playerPlaysWhite = true);
        blackRadio.addActionListener(e -> playerPlaysWhite = false);

        radioPanel.add(whiteRadio);
        radioPanel.add(blackRadio);

        gbc.gridx = 1;
        panel.add(radioPanel, gbc);

        return panel;
    }

    private JLabel createSettingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_COLOR);
        label.setPreferredSize(new Dimension(100, 25));
        return label;
    }

    private JRadioButton createStyledRadio(String text, boolean selected) {
        JRadioButton radio = new JRadioButton(text, selected);
        radio.setOpaque(false);
        radio.setFont(LABEL_FONT);
        radio.setForeground(DISABLED_TEXT_COLOR);
        radio.setFocusPainted(false);
        radio.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return radio;
    }

    /** Customizes JComboBox appearance */
    private void customizeCombo(JComboBox<String> box) {
        box.setFont(LABEL_FONT);
        box.setBackground(Color.WHITE);
        box.setForeground(TEXT_COLOR);
        box.setFocusable(false);
        box.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? PRIMARY_COLOR : Color.WHITE);
                setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
                setBorder(new EmptyBorder(8, 12, 8, 12));
                return this;
            }
        });
    }

    /** Creates the music toggle button */
    private JToggleButton createMusicToggle() {
        JToggleButton toggle = new JToggleButton("Music: OFF") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        toggle.setFont(BUTTON_FONT);
        toggle.setForeground(TEXT_COLOR);
        toggle.setBackground(SECONDARY_COLOR);
        toggle.setFocusPainted(false);
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setOpaque(false);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setBorder(new EmptyBorder(12, 24, 12, 24));
        toggle.setPreferredSize(new Dimension(180, 48));

        toggle.addActionListener(e -> {
            MusicManager musicManager = MusicManager.getInstance();
            
            if (toggle.isSelected()) {
                toggle.setText("Music: ON");
                animateColorChange(toggle, toggle.getBackground(), ACCENT_COLOR);
                toggle.setForeground(Color.WHITE);
                musicManager.enableMusic();
            } else {
                toggle.setText("Music: OFF");
                animateColorChange(toggle, toggle.getBackground(), SECONDARY_COLOR);
                toggle.setForeground(TEXT_COLOR);
                musicManager.disableMusic();
            }
        });

        return toggle;
    }
    
    /** Creates the volume control button */
    private JButton createVolumeButton() {
        JButton btn = new JButton("Volume") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(BUTTON_FONT);
        btn.setForeground(TEXT_COLOR);
        btn.setBackground(SECONDARY_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 24, 12, 24));
        btn.setPreferredSize(new Dimension(150, 48));

        btn.addActionListener(e -> {
            MusicManager.getInstance().showVolumeControl(this);
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateColorChange(btn, btn.getBackground(), SECONDARY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateColorChange(btn, btn.getBackground(), SECONDARY_COLOR);
            }
        });

        return btn;
    }

    /** Loads logo image or fallback text */
    private JLabel createLogoLabel(String path) {
        JLabel label;
        int size = 80;
        try {
            URL logoUrl = getClass().getResource(path);
            if (logoUrl != null) {
                ImageIcon icon = new ImageIcon(logoUrl);
                Image scaledImage = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                label = new JLabel(new ImageIcon(scaledImage));
            } else {
                label = new JLabel("CHESS", SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, size));
            }
        } catch (Exception e) {
            label = new JLabel("CHESS", SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, size));
        }
        return label;
    }

    /** Handles switching between modes */
    private void setMode(String mode) {
        selectedMode = mode;
        boolean vsAI = mode.equals("Play vs AI");

        highlightSelected(btnTwoPlayers, !vsAI);
        highlightSelected(btnVsAI, vsAI);

        difficultyBox.setEnabled(vsAI);
        whiteRadio.setEnabled(vsAI);
        blackRadio.setEnabled(vsAI);

        Color activeColor = vsAI ? TEXT_COLOR : DISABLED_TEXT_COLOR;
        whiteRadio.setForeground(activeColor);
        blackRadio.setForeground(activeColor);
    }

    /** Highlights selected button with smooth color animation */
    private void highlightSelected(JButton btn, boolean selected) {
        Color targetBg = selected ? PRIMARY_COLOR : SECONDARY_COLOR;
        Color targetFg = selected ? Color.WHITE : TEXT_COLOR;

        animateColorChange(btn, btn.getBackground(), targetBg);
        btn.setForeground(targetFg);
    }

    /** Creates the Start Game button with gradient effect */
    private JButton createStartButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, getBackground(),
                        0, getHeight(), getBackground().darker()
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(START_BUTTON_FONT);
        btn.setBackground(PRIMARY_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(16, 50, 16, 50));
        btn.setPreferredSize(new Dimension(350, 60));

        btn.addActionListener(e -> {
            if (startGameListener != null) {
                startGameListener.onStartGame(
                        selectedMode.equals("Play vs AI"),
                        selectedDifficulty,
                        playerPlaysWhite
                );
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateColorChange(btn, btn.getBackground(), PRIMARY_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateColorChange(btn, btn.getBackground(), PRIMARY_COLOR);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(PRIMARY_PRESSED_COLOR);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(PRIMARY_COLOR);
            }
        });

        return btn;
    }
    
    // ==================== Music State Management ====================
    
    /**
     * Cập nhật trạng thái toggle button từ MusicManager
     */
    private void updateMusicToggleState() {
        if (musicToggle != null) {
            MusicManager musicManager = MusicManager.getInstance();
            boolean isEnabled = musicManager.isMusicEnabled();
            
            musicToggle.setSelected(isEnabled);
            if (isEnabled) {
                musicToggle.setText("🎵 Music: ON");
                musicToggle.setBackground(ACCENT_COLOR);
                musicToggle.setForeground(Color.WHITE);
            } else {
                musicToggle.setText("Music: OFF");
                musicToggle.setBackground(SECONDARY_COLOR);
                musicToggle.setForeground(TEXT_COLOR);
            }
        }
    }
}
