/**
 * SEG2105 Assignment 3- Task 1
 */
public class MusicPlayerTask1 {
    
    //file path to sounds folder
    private static final String SOUNDS_PATH = "sounds/";
    
    //filePlayer object to play audio files
    private static FilePlayer player = new FilePlayer();
    
    //lock object so that threads will synchronize
    private static final Object lock = new Object();
    
    //a boolean flag to track whose turn it is (true = thread 1's turn, false = thread 2's turn)
    private static boolean thread1Turn = true;
    
    //boolean flagg to signal when it's time to play the final note together
    private static boolean playFinalNote = false;
    
    //a counter to check both threads are ready before playing final note
    private static int threadsReady = 0;
    
    public static void main(String[] args) {
        System.out.println("Thread 1 plays: do, mi, sol, si, do-octave");
        System.out.println("Thread 2 plays: re, fa, la, do-octave");
        
        
        //creating thread 1
        Thread thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    
                    synchronized(lock) {
                        
                        while (!thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 1: Playing do");
                        player.play(SOUNDS_PATH + "do.wav");
                        //time delay before each note
                        Thread.sleep(500); 
                        
                        //switching turn to Thread 2
                        thread1Turn = false;
                        lock.notify(); 
                    }
                    
                    
                    synchronized(lock) {
                        
                        while (!thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 1: Playing mi");
                        player.play(SOUNDS_PATH + "mi.wav");
                        Thread.sleep(500);
                        
                        
                        thread1Turn = false;
                        lock.notify();
                    }
                    
                    
                    synchronized(lock) {
                        while (!thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 1: Playing sol");
                        player.play(SOUNDS_PATH + "sol.wav");
                        Thread.sleep(500);
                        
                       
                        thread1Turn = false;
                        lock.notify();
                    }
                    
                    
                    synchronized(lock) {
                        while (!thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 1: Playing si");
                        player.play(SOUNDS_PATH + "si.wav");
                        Thread.sleep(500);
                        
                      
                        thread1Turn = false;
                          //changing boolean flag the final note
                        playFinalNote = true; 
                        // 
                        lock.notifyAll(); 
                    }
                    
                    
                    synchronized(lock) {
                        
                        while (!playFinalNote || !thread1Turn) {
                            lock.wait();
                        }
                        
                       
                        threadsReady++;
                        lock.notifyAll();
                        
                        
                        while (threadsReady < 2) {
                            lock.wait();
                        }
                    }
                    
                    //both threads play at same time
                    System.out.println("Thread 1: Playing do-octave (same time)");
                    player.play(SOUNDS_PATH + "do-octave.wav");
                    Thread.sleep(500); 
                    
                } catch (InterruptedException e) {
                    System.err.println("Thread 1 was interrupted!");
                    e.printStackTrace();
                }
            }
        });
        
        //creating thread 2
        Thread thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                
                    synchronized(lock) {
                        
                        while (thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 2: Playing re");
                        player.play(SOUNDS_PATH + "re.wav");
                        Thread.sleep(500);
                        
                        
                        thread1Turn = true;
                        lock.notify();
                    }
                    
                    //
                    synchronized(lock) {
                        while (thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 2: Playing fa");
                        player.play(SOUNDS_PATH + "fa.wav");
                        Thread.sleep(500);
                        
                        
                        thread1Turn = true;
                        lock.notify();
                    }
                    
                    
                    synchronized(lock) {
                        while (thread1Turn) {
                            lock.wait();
                        }
                        System.out.println("Thread 2: Playing la");
                        player.play(SOUNDS_PATH + "la.wav");
                        Thread.sleep(500);
                        
                        
                        thread1Turn = true;
                        lock.notify();
                    }
                    
                   
                    synchronized(lock) {
                        
                        while (!playFinalNote) {
                            lock.wait();
                        }
                        
                        thread1Turn = true;
                        lock.notifyAll();
                        
                       
                        while (threadsReady < 1) {
                            lock.wait();
                        }
                        
                        
                        threadsReady++;
                        lock.notifyAll();
                        
                        
                        while (threadsReady < 2) {
                            lock.wait();
                        }
                    }
                    
                    
                    System.out.println("Thread 2: Playing do-octave (same time)");
                    player.play(SOUNDS_PATH + "do-octave.wav");
                    Thread.sleep(1000);
                    
                } catch (InterruptedException e) {
                    System.err.println("Thread 2 was interrupted!");
                    e.printStackTrace();
                }
            }
        });
        
        //starting both threads
        thread1.start();
        thread2.start();
        
        //wait for both threads to complete before leaving
        try {
            thread1.join(); 
            thread2.join(); 

        } catch (InterruptedException e) {
            System.err.println("Main thread was interrupted!");

            e.printStackTrace();
        }
    }
}