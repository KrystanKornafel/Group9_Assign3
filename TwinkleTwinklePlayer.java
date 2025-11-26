/**
 * SEG2105 Assignment 3- Task 2
 */
public class TwinkleTwinklePlayer {
    
    //file path to the sounds folder
    private static final String SOUNDS_PATH = "sounds/";
    
    //filePlayer object to play audio files
    private static FilePlayer player = new FilePlayer();
    
    //a list of strings containing the entire twinkle twinkle little star song
    //each string is a note that is going to be played
    private static String[] twinkleSong = {
        
        "do", "do", "sol", "sol", "la", "la", "sol",
        
        "fa", "fa", "mi", "mi", "re", "re", "do",
        
        "sol", "sol", "fa", "fa", "mi", "mi", "re",
        
        "sol", "sol", "fa", "fa", "mi", "mi", "re",
        
        "do", "do", "sol", "sol", "la", "la", "sol",
        
        "fa", "fa", "mi", "mi", "re", "re", "do"
    };
    
    //lock object so that threads will synchronize
    private static final Object lock = new Object();
    
    //an integer which tracks which note we're currently playing, will be the index in the song array
    private static int currentNoteIndex = 0;
    
    //2 flags, each to control which thread will play next
    private static boolean thread1CanPlay = false;
    private static boolean thread2CanPlay = false;
    
    //a boolean flag which helps to tell when the song is complete
    private static boolean songComplete = false;
    
    public static void main(String[] args) {
        System.out.println("Thread 1 plays: do, mi, sol, si");
        System.out.println("Thread 2 plays: re, fa, la");
       
        
        //creating thread1
        Thread thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                //a while loop to keep playing until the song is complete
                while (true) {
                    try {
                        synchronized(lock) {
                            
                            while (!thread1CanPlay && !songComplete) {
                                lock.wait();
                            }
                            
                            
                            if (songComplete) {
                                break;
                            }
                            
                            
                            String note = twinkleSong[currentNoteIndex];
                            
                            //checking if this note belongs to Thread 1
                            if (note.equals("do") || note.equals("mi") || 
                                note.equals("sol") || note.equals("si")) {
                                
                                // Play the note
                                System.out.println("Thread 1: Playing " + note);
                                player.play(SOUNDS_PATH + note + ".wav");
                                Thread.sleep(500); // Wait for note to finish
                                
                                //move to next note
                                currentNoteIndex++;
                                
                                
                                if (currentNoteIndex >= twinkleSong.length) {
                                    songComplete = true;

                                    lock.notifyAll(); 
                                    break;
                                }
                            }
                            
                            
                            thread1CanPlay = false;
                            lock.notifyAll();
                        }
                        
                    } catch (InterruptedException e) {
                        System.err.println("Thread 1 was interrupted!");
                        e.printStackTrace();
                        break;
                    }
                }
            }
        });
        
        //creating thread2
        Thread thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                
                while (true) {
                    try {
                        synchronized(lock) {
                            
                            while (!thread2CanPlay && !songComplete) {
                                lock.wait();
                            }
                            
                            
                            if (songComplete) {
                                break;
                            }
                            
                           
                            String note = twinkleSong[currentNoteIndex];
                            
                            
                            if (note.equals("re") || note.equals("fa") || note.equals("la")) {
                                
                                
                                System.out.println("Thread 2: Playing " + note );
                                player.play(SOUNDS_PATH + note + ".wav");
                                Thread.sleep(500); 
                                
                                
                                currentNoteIndex++;
                                
                                
                                if (currentNoteIndex >= twinkleSong.length) {
                                    songComplete = true;
                                    lock.notifyAll(); 
                                    break;
                                }
                            }
                            
                            
                            thread2CanPlay = false;
                            lock.notifyAll();
                        }
                        
                    } catch (InterruptedException e) {
                        System.err.println("Thread 2 was interrupted!");
                        e.printStackTrace();
                        break;
                    }
                }
            }
        });
        
        //starting both threads
        thread1.start();
        thread2.start();
        
        //
        //blockof code that determines which thread should play each note
        try {
            while (currentNoteIndex < twinkleSong.length) {
                synchronized(lock) {
                    
                    String nextNote = twinkleSong[currentNoteIndex];
                    
                    //check which thread should play this note and change its flag
                    //checking for thread1
                    if (nextNote.equals("do") || nextNote.equals("mi") || 
                        nextNote.equals("sol") || nextNote.equals("si")) {
                        //changing thread1 flag
                        thread1CanPlay = true;
                        lock.notifyAll(); 
                    } 
                    //cheching for thread 2
                    else if (nextNote.equals("re") || nextNote.equals("fa") || 
                             nextNote.equals("la")) {

                        //changing threa 2 flag
                        thread2CanPlay = true;
                        lock.notifyAll(); 
                    }
                    
                    
                    while ((thread1CanPlay || thread2CanPlay) && !songComplete) {
                        lock.wait();
                    }
                    
                    
                    if (songComplete) {
                        break;
                    }
                }
            }
            
            
            synchronized(lock) {
                songComplete = true;
                lock.notifyAll();
            }
            
             //wait for both threads to complete before leaving
            thread1.join();
            thread2.join();
            
            
        } catch (InterruptedException e) {
            System.err.println("Main thread was interrupted!");
            e.printStackTrace();
        }
    }
}