public class TwinkleTwinklePlayer {

    private static final Object lock = new Object();
    private static int index = 0;

    static String[] song = {
            "do.wav","do.wav","sol.wav","sol.wav","la.wav","la.wav","sol.wav",
            "fa.wav","fa.wav","mi.wav","mi.wav","re.wav","re.wav","do.wav",

            "sol.wav","sol.wav","fa.wav","fa.wav","mi.wav","mi.wav","re.wav",
            "sol.wav","sol.wav","fa.wav","fa.wav","mi.wav","mi.wav","re.wav",

            "do.wav","do.wav","sol.wav","sol.wav","la.wav","la.wav","sol.wav",
            "fa.wav","fa.wav","mi.wav","mi.wav","re.wav","re.wav","do.wav"
    };

    public static void main(String[] args) {
        FilePlayer player = new FilePlayer();

        Thread t1 = new Thread(() -> playSong(player, new String[]{
                "do.wav", "mi.wav", "sol.wav", "si.wav", "do-octave.wav"
        }));

        Thread t2 = new Thread(() -> playSong(player, new String[]{
                "re.wav", "fa.wav", "la.wav", "do-octave.wav"
        }));

        t1.start();
        t2.start();
    }

    private static void playSong(FilePlayer player, String[] allowed) {
        while (true) {
            synchronized (lock) {

                if (index >= song.length)
                    return;

                String needed = song[index];

                if (!isAllowed(needed, allowed)) {
                    try { lock.wait(); } catch (Exception e) {}
                    continue;
                }

                player.play("sounds/" + needed);

                index++;
                lock.notifyAll();
            }

            try { Thread.sleep(350); } catch (Exception e) {}
        }
    }

    private static boolean isAllowed(String note, String[] allowed) {
        for (String a : allowed)
            if (a.equals(note))
                return true;
        return false;
    }
}
