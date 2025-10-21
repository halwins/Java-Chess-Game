package com.UI;

import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

/**
 * Singleton Music Manager - Quản lý nhạc nền xuyên suốt các frame
 */
public class MusicManager {
    
    private static MusicManager instance;
    
    private Clip musicClip;
    private boolean isMusicEnabled = false;
    private String currentMusicPath = "/sounds/sound-1.wav";
    private float volume = -35.0f;

    // Private constructor for Singleton
    private MusicManager() {
    }
    
    /**
     * Lấy instance duy nhất của MusicManager
     */
    public static synchronized MusicManager getInstance() {
        if (instance == null) {
            instance = new MusicManager();
        }
        return instance;
    }
    
    /**
     * Bật nhạc nền
     */
    public void enableMusic() {
        isMusicEnabled = true;
        if (musicClip == null || !musicClip.isRunning()) {
            playMusic();
        }
    }
    
    /**
     * Tắt nhạc nền
     */
    public void disableMusic() {
        isMusicEnabled = false;
        stopMusic();
    }
    
    /**
     * Toggle music on/off
     */
    public void toggleMusic() {
        if (isMusicEnabled) {
            disableMusic();
        } else {
            enableMusic();
        }
    }
    
    /**
     * Kiểm tra nhạc có đang bật không
     */
    public boolean isMusicEnabled() {
        return isMusicEnabled;
    }
    
    /**
     * Kiểm tra nhạc có đang phát không
     */
    public boolean isMusicPlaying() {
        return musicClip != null && musicClip.isRunning();
    }
    
    /**
     * Phát nhạc nền với loop liên tục
     */
    private void playMusic() {
        stopMusic(); // Stop any existing music first
        
        try {
            int randomTrack = (int)(Math.random() * 5) + 1; 
            currentMusicPath = "/sounds/sound-" + randomTrack + ".wav";
            URL soundUrl = getClass().getResource(currentMusicPath);
            if (soundUrl == null) {
                System.err.println("Sound file not found: " + currentMusicPath);
                System.err.println("Please add music file to: src/main/resources/sounds/");
                return;
            }
            
            // Load audio
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundUrl);
            musicClip = AudioSystem.getClip();
            musicClip.open(audioStream);
            
            // Set volume
            if (musicClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volumeControl = (FloatControl) musicClip.getControl(FloatControl.Type.MASTER_GAIN);
                volumeControl.setValue(volume);
            }
            
            // Loop continuously
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
            musicClip.start();
            
            System.out.println("🎵 Background music started: " + currentMusicPath);
            
        } catch (UnsupportedAudioFileException e) {
            System.err.println("Unsupported audio format: " + currentMusicPath);
            System.err.println("Please use WAV format for background music");
        } catch (Exception e) {
            System.err.println("Error playing music: " + e.getMessage());
        }
    }
    
    /**
     * Dừng nhạc nền
     */
    private void stopMusic() {
        if (musicClip != null) {
            if (musicClip.isRunning()) {
                musicClip.stop();
            }
            musicClip.close();
            musicClip = null;
            System.out.println("Background music stopped");
        }
    }
    
    /**
     * Đảm bảo nhạc đang phát nếu được bật
     * Gọi phương thức này khi chuyển frame
     */
    public void ensureMusicPlaying() {
        if (isMusicEnabled && (musicClip == null || !musicClip.isRunning())) {
            playMusic();
        }
    }
    
    /**
     * Đặt đường dẫn file nhạc mới
     */
    public void setMusicPath(String path) {
        this.currentMusicPath = path;
        if (isMusicEnabled) {
            playMusic(); // Restart with new music
        }
    }
    
    /**
     * Đặt âm lượng (-80.0 đến 6.0 dB)
     */
    public void setVolume(float volumeDb) {
        this.volume = Math.max(-80.0f, Math.min(6.0f, volumeDb));
        
        if (musicClip != null && musicClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volumeControl = (FloatControl) musicClip.getControl(FloatControl.Type.MASTER_GAIN);
            volumeControl.setValue(volume);
        }
    }
    
    /**
     * Lấy âm lượng hiện tại
     */
    public float getVolume() {
        return volume;
    }
    
    /**
     * Cleanup khi thoát ứng dụng
     */
    public void cleanup() {
        stopMusic();
        isMusicEnabled = false;
    }
    
    /**
     * Hiển thị popup điều chỉnh âm lượng
     */
    public void showVolumeControl(Component parent) {
        JDialog volumeDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Volume Control", true);
        volumeDialog.setUndecorated(true);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow effect
                for (int i = 0; i < 8; i++) {
                    g2.setColor(new Color(0, 0, 0, 10 - i));
                    g2.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 12, 12);
                }
                
                // White background
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 12, 12);
                g2.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout(0, 15));
        mainPanel.setBorder(new EmptyBorder(30, 30, 25, 30));
        mainPanel.setOpaque(false);
        
        // Title
        JLabel titleLabel = new JLabel("Volume Control");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.decode("#2563EB"));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Volume panel
        JPanel volumePanel = new JPanel(new BorderLayout(10, 10));
        volumePanel.setOpaque(false);
        
        // Current volume label
        float currentDbVolume = getVolume();
        int currentPercentVolume = dbToPercent(currentDbVolume);
        JLabel volumeLabel = new JLabel(currentPercentVolume + "%");
        volumeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        volumeLabel.setForeground(Color.decode("#1E293B"));
        volumeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        volumePanel.add(volumeLabel, BorderLayout.NORTH);
        
        // Slider panel
        JPanel sliderPanel = new JPanel(new BorderLayout(10, 0));
        sliderPanel.setOpaque(false);
        
        // JLabel minLabel = new JLabel("");
        // minLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        // sliderPanel.add(minLabel, BorderLayout.WEST);
        
        JSlider volumeSlider = new JSlider(0, 100, currentPercentVolume);
        volumeSlider.setOpaque(false);
        volumeSlider.setPreferredSize(new Dimension(250, 40));
        volumeSlider.setFocusable(false);
        
        // Customize slider appearance
        volumeSlider.setUI(new javax.swing.plaf.basic.BasicSliderUI(volumeSlider) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Rectangle trackBounds = trackRect;
                int cy = (trackBounds.height / 2) - 3;
                int cw = trackBounds.width;
                
                // Background track
                g2.setColor(Color.decode("#E2E8F0"));
                g2.fillRoundRect(trackBounds.x, trackBounds.y + cy, cw, 6, 6, 6);
                
                // Filled track
                int filledWidth = (int) ((volumeSlider.getValue() / 100.0) * cw);
                GradientPaint gradient = new GradientPaint(
                    trackBounds.x, 0, Color.decode("#10B981"),
                    trackBounds.x + filledWidth, 0, Color.decode("#059669")
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(trackBounds.x, trackBounds.y + cy, filledWidth, 6, 6, 6);
                
                g2.dispose();
            }
            
            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Rectangle knobBounds = thumbRect;
                int w = 18;
                int h = 18;
                
                // Shadow
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillOval(knobBounds.x - 1, knobBounds.y + 1, w, h);
                
                // Thumb
                g2.setColor(Color.WHITE);
                g2.fillOval(knobBounds.x, knobBounds.y, w, h);
                
                // Border
                g2.setColor(Color.decode("#10B981"));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(knobBounds.x + 1, knobBounds.y + 1, w - 2, h - 2);
                
                g2.dispose();
            }
        });
        
        volumeSlider.addChangeListener(e -> {
            int percent = volumeSlider.getValue();
            volumeLabel.setText(percent + "%");
            float db = percentToDb(percent);
            setVolume(db);
        });
        
        sliderPanel.add(volumeSlider, BorderLayout.CENTER);
        
        // JLabel maxLabel = new JLabel("🔊");
        // maxLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        // sliderPanel.add(maxLabel, BorderLayout.EAST);
        
        volumePanel.add(sliderPanel, BorderLayout.CENTER);
        
        mainPanel.add(volumePanel, BorderLayout.CENTER);
        
        // Close button
        JButton closeButton = new JButton("Done") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, getBackground(),
                    0, getHeight(), getBackground().darker()
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(Color.decode("#2563EB"));
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setOpaque(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setBorder(new EmptyBorder(12, 40, 12, 40));
        closeButton.setPreferredSize(new Dimension(150, 45));
        
        closeButton.addMouseListener(new MouseAdapter() {
            Color original = Color.decode("#2563EB");
            Color hover = Color.decode("#1D4ED8");
            
            @Override
            public void mouseEntered(MouseEvent e) {
                closeButton.setBackground(hover);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                closeButton.setBackground(original);
            }
        });
        
        closeButton.addActionListener(e -> volumeDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        volumeDialog.setContentPane(mainPanel);
        volumeDialog.setSize(380, 250);
        volumeDialog.setLocationRelativeTo(parent);
        volumeDialog.setVisible(true);
    }
    
    /**
     * Chuyển đổi dB sang phần trăm (0-100)
     */
    private int dbToPercent(float db) {
        // Map -80dB to 6dB -> 0% to 100%
        // -80 = 0%, -35 = ~50%, 0 = ~93%, 6 = 100%
        float normalized = (db + 80.0f) / 86.0f; // Range: 0.0 to 1.0
        return Math.round(normalized * 100);
    }
    
    /**
     * Chuyển đổi phần trăm (0-100) sang dB
     */
    private float percentToDb(int percent) {
        // Map 0% to 100% -> -80dB to 6dB
        float normalized = percent / 100.0f;
        return -80.0f + (normalized * 86.0f);
    }
}
