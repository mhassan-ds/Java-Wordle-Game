// Written by hassan926
import java.io.FileNotFoundException;
import java.util.Scanner;
public class WordleApp {
    public static void main(String [] args) {
        Wordle runWordle = new Wordle("sgb-words.txt");
        Scanner scnr = new Scanner(System.in); // instantiate Wordle class & Scanner

        System.out.println("Welcome to Wordle! Start by entering a 5 letter word");

        for (int attempt = 0; attempt < 6; attempt++) { //6 loops for 6 attempts
            boolean validInput = false;
            String userGuess = "";
            
            while (!validInput) {
                System.out.print("Enter a five letter word: ");
                userGuess = scnr.nextLine();

                if ((userGuess.length() == 5) && (userGuess.matches("^[A-Za-z]+$"))) { //basic validation
                    validInput = true;
                } else {
                    System.out.println("Invalid input. Enter only 5 letters.");
                }
            }
            
            
            boolean won = runWordle.compareWord(userGuess); //sends the guess
            
            
            displayGuesses(runWordle); //updates guesses display
            
            
            displayKeyboard(runWordle); //updates keybpard display
            
            
            if (won) {
                System.out.println("Congratulations! You guessed the word!"); //user won
                try {
                    runWordle.saveWordBank();
                } catch (FileNotFoundException f) {
                    System.out.println("Sorry, could not save word bank to file.");
                }
                scnr.close(); 
                return;
            }
        }
        
        // If we get here, player used all 6 attempts
        System.out.println("Sorry, you're out of attempts! The word was: " + 
                           runWordle.getSecretWord()); //show the chosenWordle
        
        try {
            runWordle.saveWordBank();
        } catch (FileNotFoundException f) {
            System.out.println("Sorry, could not save word bank to file.");
        }

        scnr.close();
    }

    
    public static void displayGuesses(Wordle game) {
        String[] guesses = game.getGuesses();
        char[][] colors = game.getGuessColors();
        int attempts = game.getAttempts();
    
        System.out.println("\nYour Guesses: ");
    
        for (int i = 0; i < attempts; i++) { //for each guess made
            if (guesses[i] != null) { //for each letter in that guess
                for (int j = 0; j < 5; j++) {
                    char letter = guesses[i].charAt(j);
                    char color = colors[i][j];
                
                    switch (color) { //uses the colors mapped earlier to display
                        case 'G':
                            System.out.print("\u001B[42m" + letter + "\u001B[0m");
                            break;
                        case 'Y':
                            System.out.print("\u001B[43m" + letter + "\u001B[0m");
                            break;
                        case 'K':
                            System.out.print("\u001B[100m" + letter + "\u001B[0m");
                            break;
                        default:
                            System.out.print(letter);
                    }
                }
                System.out.println(); 
            }
        }
        System.out.println();
    }

    public static void displayKeyboard(Wordle game) {
        char[] keyboardStatus = game.getKeyboardStatus();
    
    
        String[] rows = {
            "QWERTYUIOP",
            "ASDFGHJKL",
            "ZXCVBNM"
        };
    
        System.out.println("\nKeyboard: ");
    
        for (String row : rows) { //for each keyboard row
            for (int i = 0; i < row.length(); i++) { //for each key in that row
                char letter = row.charAt(i);
                int index = letter - 'A';  
                char color = keyboardStatus[index];
            
                switch (color) { //uses the colors mapped earlier to display
                    case 'G':
                        System.out.print("\u001B[42m " + letter + " \u001B[0m");
                        break;
                    case 'Y':
                        System.out.print("\u001B[43m " + letter + " \u001B[0m");
                        break;
                    case 'K':
                        System.out.print("\u001B[100m " + letter + " \u001B[0m");
                        break;
                    default: 
                        System.out.print(" " + letter + " ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }
}