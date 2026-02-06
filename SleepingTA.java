import java.util.Scanner;
import java.util.concurrent.Semaphore;

public class SleepingTA{

    static final int MAX_CHAIRS = 3;    
    static final int MAX_HELP = 3;      

    
    static Semaphore studentReady = new Semaphore(0);   
    static Semaphore taReady = new Semaphore(0);        

   
    static final Object mutex = new Object();

    static int waitingStudents = 0;     
    static int totalHelpRequired = 0;
    static int totalHelpDone = 0;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("How many students? ");
        int num = sc.nextInt();
        sc.close();

        totalHelpRequired = num * MAX_HELP;

        
        Thread ta = new Thread(new TA(), "TA");
        ta.start();

        
        Thread[] students = new Thread[num];
        for (int i = 0; i < num; i++) {
            int id = i + 1;
            students[i] = new Thread(new Student(id), "Student-" + id);
            students[i].start();
        }

       
        for (Thread t : students) t.join();

        
        ta.join();

        System.out.println("All help sessions complete. Program ends.");
    }


   
    static class Student implements Runnable {
        int id;

        Student(int id) { this.id = id; }

        @Override
        public void run() {

            int helped = 0;

            System.out.println("[Student " + id + "] created");

            while (helped < MAX_HELP) {

                try { Thread.sleep(1000); } catch (Exception e) {}

                synchronized (mutex) {
                    if (waitingStudents < MAX_CHAIRS) {
                        waitingStudents++;
                        System.out.println("[Student " + id + "] sits. Waiting = " + waitingStudents);
                    } else {
                        // no chairs → come later
                        System.out.println("[Student " + id + "] finds no chairs. Will return.");
                        continue;
                    }
                }

                // notify TA that someone is waiting
                studentReady.release();

                try {
                    // wait until TA calls this student
                    taReady.acquire();
                } catch (Exception e) {}

                // TA helps student here
                helped++;
                System.out.println("[Student " + id + "] got help (" + helped + "/" + MAX_HELP + ")");
            }

            System.out.println("[Student " + id + "] done & exits.");
        }
    }


  
    static class TA implements Runnable {

        @Override
        public void run() {
            System.out.println("[TA] Ready and waiting.");

            while (true) {
                try {
                    // wait for a student to arrive
                    studentReady.acquire();
                } catch (Exception e) {}

                synchronized (mutex) {
                    waitingStudents--;
                }

                System.out.println("[TA] Helping a student...");
                try { Thread.sleep(1500); } catch (Exception e) {}

                taReady.release();   // tell student help is done

                synchronized (mutex) {
                    totalHelpDone++;
                    System.out.println("[TA] Finished help (" + totalHelpDone + "/" + totalHelpRequired + ")");
                    if (totalHelpDone >= totalHelpRequired) break;
                }
            }

            System.out.println("[TA] All tasks done. TA exits.");
        }
    }
}