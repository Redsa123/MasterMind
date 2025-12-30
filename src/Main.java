import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        int guessRange = 6;
        int guessNumbers = 4;
        Scanner scanner = new Scanner(System.in);

        Thread masterMindThread = new Thread(new MasterMind(guessRange, guessNumbers, scanner));

        masterMindThread.start();

        try {
            masterMindThread.join();
        } catch (InterruptedException e) {
            System.out.println("MasterMind thread was interrupted.");
        } finally {
            scanner.close();
        }
    }
}
