import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundManager {

    private static final String SOUND_DIR = "src/sounds/";

    public static void playSound(String filename, boolean muted) {
        if (muted) return;
        try {
            File soundFile = new File(SOUND_DIR + filename);
            if (!soundFile.exists()) {
                System.err.println("Sound file not found: " + soundFile.getPath());
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public static Clip loopSound(String filename, boolean muted) {
        if (muted) return null;

        try {
            File soundFile = new File(SOUND_DIR + filename);
            System.out.println("Trying to loop: " + soundFile.getAbsolutePath());

            if (!soundFile.exists()) {
                System.err.println("Sound file not found: " + soundFile.getPath());
                return null;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            return clip;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
            return null;
        }
    }
}
