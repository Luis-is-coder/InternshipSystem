/*
 * InternshipUser.java
 * Class: DIT/2A/02
 * Student ID: P2535045
 * Student Name: Bhone Theinkha Naing
 *
 * Entry point for the Internship Enquiry System.
 *
 * This class no longer contains any menu logic -- EnquiryGUI is now the
 * whole user interface. All this class does is open that window safely and
 * wait for it to close.
 */
package memberA_CA2;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import memberB.SoundManager;

public class InternshipUser {

    /** Lets this subsystem still be run on its own for testing. */
    public static void main(String[] args) {
        run();
    }

    /**
     * Opens the Enquiry window and does not return until the user closes it.
     *
     * The waiting matters: MainMenu calls this method and then loops back to
     * show its own menu. Without the wait, setVisible(true) would return
     * immediately and MainMenu's dialog would pop up on top of the Enquiry
     * window, which looks broken.
     *
     * A CountDownLatch is a one-shot gate: this thread waits at await() until
     * the window listener calls countDown().
     */
    public static void run() {
        final CountDownLatch closed = new CountDownLatch(1);

        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                EnquiryGUI frame = new EnquiryGUI();

                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        closed.countDown();   // release the waiting thread
                    }
                });

                SoundManager.playStartup();
                frame.setVisible(true);
            }
        });

        try {
            closed.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}