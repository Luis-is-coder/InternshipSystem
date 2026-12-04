
package memberB;

/**
 * Class:      DIT/2A/02
 * Student ID: P2535128
 * Name:       Pyae Phyo Maung
 */
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

public class SoundManager {

    private static final float SAMPLE_RATE = 44100f;
    private static final float VOLUME      = 0.25f;

    // -------------------------------------------------------------------------
    // Public sound presets
    // -------------------------------------------------------------------------

    /** Two rising notes — played on successful add/update. */
    public static void playSuccess() {
        new Thread(() -> {
            playNote(523, 100);  // C5
            playNote(784, 180);  // G5
        }).start();
    }

    /** Two falling notes — played on error or validation failure. */
    public static void playError() {
        new Thread(() -> {
            playNote(330, 120);  // E4
            playNote(220, 220);  // A3
        }).start();
    }

    /** Short descending tone — played on record deletion. */
    public static void playDelete() {
        new Thread(() -> {
            playNote(440, 100);  // A4
            playNote(330, 180);  // E4
        }).start();
    }

    /** Brief high tick — played on menu selection. */
    public static void playClick() {
        new Thread(() -> playNote(900, 55)).start();
    }

    /** Four-note ascending fanfare — played on application startup. */
    public static void playStartup() {
        new Thread(() -> {
            playNote(523, 120);   // C5
            playNote(659, 120);   // E5
            playNote(784, 120);   // G5
            playNote(1047, 300);  // C6
        }).start();
    }

    /** Four-note descending farewell — played after a successful save-and-exit. */
    public static void playGoodbye() {
        new Thread(() -> {
            playNote(784, 150);  // G5
            playNote(659, 150);  // E5
            playNote(523, 150);  // C5
            playNote(392, 350);  // G4 - longer tail, gives it a "resolved/finished" feel
        }).start();
    }

    // -------------------------------------------------------------------------
    // Core tone generator
    // -------------------------------------------------------------------------

    /**
     * Plays a sine wave at the set frequency.
     * Ends with a fade-out to avoid clicks.
     */

    private static void playNote(int freqHz, int durationMs) {
        try {
            int    samples = (int)(SAMPLE_RATE * durationMs / 1000);
            byte[] buffer  = new byte[samples * 2]; // 16-bit mono = 2 bytes per sample

            for (int i = 0; i < samples; i++) {
                double angle    = 2.0 * Math.PI * i * freqHz / SAMPLE_RATE;
                // Fade out over the last 50 ms to remove end-of-note click
                double fadeOut  = Math.min(1.0, (double)(samples - i) / (SAMPLE_RATE * 0.05));
                short  value    = (short)(Math.sin(angle) * Short.MAX_VALUE * VOLUME * fadeOut);
                buffer[i * 2]     = (byte)(value & 0xFF);
                buffer[i * 2 + 1] = (byte)((value >> 8) & 0xFF);
            }

            AudioFormat     fmt  = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                line.open(fmt, buffer.length);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (LineUnavailableException ignored) {
            // Sound unavailable — silently skip
        }
    }
}