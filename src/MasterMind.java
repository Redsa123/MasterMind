import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class MasterMind implements Runnable {

    private final int guessRange;
    private final int guessNumbers;
    private Scanner scanner;

    private List<int[]> createAllArrs() {
        int arrSize = this.guessNumbers;
        List<int[]> result = new ArrayList<>();
        int[] currentSequence = new int[arrSize];

        generateRecursive(0, currentSequence, result);

        return result;
    }

    private void generateRecursive(int index, int[] currentSequence, List<int[]> result) {
        if (index == this.guessNumbers) {
            result.add(currentSequence.clone());
            return;
        }

        for (int i = 1; i <= this.guessRange; i++) {
            currentSequence[index] = i;
            generateRecursive(index + 1, currentSequence, result);
        }
    }

    private void filterList(List<int[]> allPermutations, int[] currentGuess, int userRightPlace, int userWrongPlace) {
        Iterator<int[]> iterator = allPermutations.iterator();

        while(iterator.hasNext()) {
            int[] potentialSecret = iterator.next();

            int[] calculatedFeedback = calculateMatches(potentialSecret, currentGuess);

            if (calculatedFeedback[0] != userRightPlace || calculatedFeedback[1] != userWrongPlace) {
                iterator.remove();
            }
        }
    }

    private int[] calculateMatches(int[] secret, int[] guess) {
        int rightPlace = 0;
        int wrongPlace = 0;

        int[] secretFreq = new int[this.guessRange + 1];
        int[] guessFreq = new int[this.guessRange + 1];

        for(int i = 0; i < guessNumbers; i++) {
            if (secret[i] == guess[i]) {
                rightPlace++;
            } else {
                secretFreq[secret[i]]++;
                guessFreq[guess[i]]++;
            }
        }

        for(int i = 1; i <= guessRange; i++) {
            wrongPlace += Math.min(secretFreq[i], guessFreq[i]);
        }

        return new int[]{rightPlace, wrongPlace};
    }

    MasterMind(int guessRange, int guessNumbers, Scanner scanner) {
        this.guessRange = guessRange;
        this.guessNumbers = guessNumbers;
        this.scanner = scanner;
    }

    @Override
    public void run() {
        List<int[]> allPermutations = createAllArrs();
        int attempts = 1;

        System.out.println("Think of a sequence of " + this.guessNumbers + " numbers (1-" + this.guessRange  + ").");
        System.out.println("I will try to guess it");
        System.out.println("-------------------------------------------------------------------------------");

        while(!allPermutations.isEmpty()) {
            int[] currentGuess = allPermutations.get(0);

            System.out.print("Guess #" + attempts + ": ");
            for (int i = 0; i < this.guessNumbers; i++) {
                System.out.print(currentGuess[i] + " ");
            }
            System.out.println("");

            int onRightPlace = -1;
            int onWrongPlace = -1;

            while(true) {
                try {
                    System.out.print("How many in right place? - ");
                    onRightPlace = scanner.nextInt();
                    System.out.print("How many in wrong place? - ");
                    onWrongPlace = scanner.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println("Invalid input. Please enter only integers.");
                    scanner.next();
                }
            }

            if(onRightPlace == this.guessNumbers) {
                System.out.println("I won!");
                System.out.println("I guessed it in " + attempts + " attempts!");
                break;
            }

            filterList(allPermutations, currentGuess, onRightPlace, onWrongPlace);

            if(allPermutations.isEmpty()) {
                System.out.println("Error: invalid feedback. No possible solution");
                break;
            }
            attempts++;
        }
    }
}