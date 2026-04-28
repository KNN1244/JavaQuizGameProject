package quizGame;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MusicPlayer {
    private final Clip backgroundMusic;
    private final Map<String, String> soundPaths = new HashMap<>();
    private int volume = 50; // 0–100

    public MusicPlayer() {
        // Register sounds
        soundPaths.put("correct", "src/quizGame/resources/music/correct.wav");
        soundPaths.put("wrong", "src/quizGame/resources/music/wrong.wav");
        soundPaths.put("pressed", "src/quizGame/resources/music/UIPop.wav");
        soundPaths.put("finish", "src/quizGame/resources/music/quizFinish.wav");
        soundPaths.put("alarm", "src/quizGame/resources/music/alarm.wav");
        soundPaths.put("giveUp", "src/quizGame/resources/music/giveUp.wav");
        soundPaths.put("error", "src/quizGame/resources/music/error.wav");
        soundPaths.put("success", "src/quizGame/resources/music/success.wav");

        backgroundMusic = loadClip("src/quizGame/resources/music/backgroundMusic.wav");
    }

    private Clip loadClip(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                System.out.println("Missing audio: " + path);
                return null;
            }
            AudioInputStream stream = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void playBackgroundMusic() {
        if (backgroundMusic == null) return;

        if (!backgroundMusic.isRunning()) {
            applyVolume(backgroundMusic);
            backgroundMusic.setFramePosition(0);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void fadeStopMusic(String endSound) {
        if (backgroundMusic == null) return;
        FloatControl gain =
                (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
        Timer fadeTimer = new Timer(40, null);
        fadeTimer.addActionListener(e -> {
            float current = gain.getValue();
            float min = gain.getMinimum();
            if (current <= -70) {   // fade finished
                gain.setValue(min);
                fadeTimer.stop();
                backgroundMusic.stop();
                playSound(endSound);
            } else {
                gain.setValue(current - 2.0f);   // fade step
            }
        });
        fadeTimer.start();
    }


    public void playSound(String name) {
        String path = soundPaths.get(name);
        if (path == null) return;
        try {
            Clip clip = loadClip(path); // new clip for overlapping sounds
            applyVolume(clip);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setVolume(int volume) {
        this.volume = volume;
        applyVolume(backgroundMusic);
    }

    private void applyVolume(Clip clip) {
        if (clip == null) return;
        try {
            if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            double normalized = Math.max(0, Math.min(100, volume)) / 100.0;
            if (normalized == 0) { // for log(0)
                gain.setValue(-80);
                return;
            }
            double minDb = -80.0;
            double maxDb = 0.0;
            double curve = Math.pow(normalized, 0.32);
            float dB = (float) (minDb + (curve * (maxDb - minDb)));
            gain.setValue(dB);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

