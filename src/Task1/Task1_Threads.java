package Task1;

public class Task1_Threads {
    static class EvenThread extends Thread {
        @Override
        public void run(){
            for(int i = 2; i <= 10; i+=2){
                System.out.println("Четное: " + i);
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static class OddRunnable implements Runnable {
        @Override
        public void run(){
            for(int i = 1; i <= 10; i+=2){
                System.out.println("Нечетное: " + i);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args){
        Thread evenThread = new EvenThread();
        Thread oddThread = new Thread(new OddRunnable());

        evenThread.start();
        oddThread.start();
    }
}