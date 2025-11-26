import javax.sound.sampled.*;
import java.io.File;

public class MusicPlayerTask1 {

    //lock so both threads can coordinate which note to play
    private final Object lock = new Object();

    //turn variable controls which note in the sequence should play next
    //thread 1 plays turns: 0,2,4,6,7
    //thread 2 plays turns: 1,3,5,7
    private int turn = 0;

    FilePlayer player = new FilePlayer();

    /**
     * Helper method that plays a sound and forces the other thread to wait until the sound finishes
     */
    private void playBlocking(String note) {
        try {
            File f = new File("sounds/" + note + ".wav");

            //opening audio
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);

            long duration = clip.getMicrosecondLength() / 1000;  

            //playing the sound normally using FilePlayer
            player.play("sounds/" + note + ".wav");

            //waiting for the sound to finish
            Thread.sleep(duration);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Thread 1 plays: do, mi, sol, si, do-octave
     * in slots 0,2,4,6,7
     */
    class Thread1 extends Thread {
        @Override
        public void run() {
            playIfTurn(0, "do");
            playIfTurn(2, "mi");
            playIfTurn(4, "sol");
            playIfTurn(6, "si");
            //final note played simultaneously
            playSimultaneous(7, "do-octave");   //
        }
    }

    /**
     * Thread 2 plays: re, fa, la, do-octave
     * in slots 1,3,5,7
     */
    class Thread2 extends Thread {
        @Override
        public void run() {
            playIfTurn(1, "re");
            playIfTurn(3, "fa");
            playIfTurn(5, "la");
            //final note played simultaneously
            playSimultaneous(7, "do-octave");   
        }
    }

   

    private void playIfTurn(int required, String note) {
        synchronized (lock) {
            while (turn != required) {
                try { lock.wait(); } catch (InterruptedException ignored) {}
            }

            playBlocking(note);

            turn++;         
            lock.notifyAll(); 
        }
    }

   
    private void playSimultaneous(int required, String note) {
        synchronized (lock) {
            while (turn != required) {
                try { lock.wait(); } catch (InterruptedException ignored) {}
            }

            playBlocking(note);

            turn++;         
            lock.notifyAll();
        }
    }

    public static void main(String[] args) {
        MusicPlayerTask1 mp = new MusicPlayerTask1();
        Thread t1 = mp.new Thread1();
        Thread t2 = mp.new Thread2();

        t1.start();
        t2.start();
    }
}
