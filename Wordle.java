// Written by hassa926
import java.io.File; // file io
import java.io.FileNotFoundException; // file io
import java.io.PrintWriter; // need it to save wordbank after game concludes
import java.util.Scanner; // get user input
import java.util.ArrayList; // store the file as an ArrayList (able to handle wordlist of any size)
import java.util.Random; //need to pick the chosenWord for Wordle

public class Wordle {
    /*
    lines 13-19: We don't want others to update these variables in other classes.
    */
    private ArrayList<String> wordBank = new ArrayList<>();
    private String fileName;
    private String chosenWordle;
    private int attempts = 0; // tracks user attempts starting from zero
    private String [] guesses = new String[6];
    private char [] keyboardStatus = new char[26]; // creates character array of alphabet to track changes
    private char[][] guessColors = new char[6][5]; 

    // getters for use in main method
    public String [] getGuesses() { 
        return guesses;
    }

    public char[] getKeyboardStatus() { 
        return keyboardStatus;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getSecretWord() { // shows the word at the end when player loses
        return chosenWordle;
    }

    public char[][] getGuessColors() {
    return guessColors;
    }

    private void populateWordBank() throws FileNotFoundException {
        /* 
            Reads in a file and stores it to wordBank.
        */
        File file = new File(fileName);
        Scanner scnr = new Scanner(file);

        while (scnr.hasNextLine()) {
            String line = scnr.nextLine().trim();
            if (!line.isEmpty()) { //prevents adding empty lines to wordBank
                wordBank.add(line);  
            }
        }
        scnr.close(); //prevent data leakege
    }
    private void selectSecretWordle() {
        /*
            Picks a random word as the chosenWordle, then removes it.
        */
        if (!wordBank.isEmpty()) {
            Random random = new Random();
            int randIndex = random.nextInt(wordBank.size()); //makes sure the random int isn't bigger than the wordBank size

            chosenWordle = wordBank.get(randIndex);
            wordBank.remove(randIndex); //
        } else {
            System.out.println("No words in bank to choose from!");
            System.exit(1); //terminates the program after error
        }
    }
    public Wordle(String fileName){
        /*
            Constructor for the Wordle class. 
        */
        this.fileName = fileName;
        try {
            populateWordBank();
            selectSecretWordle();

            for (int i = 0; i < keyboardStatus.length; i++ ) {
                keyboardStatus[i] = 'W'; //white as default status
            }
        } catch (FileNotFoundException f){
            String errorMessage = """
                    Error! Could not find the word file "{fileName}".
                    Please try again.
                    """.replace("{fileName}", fileName);
            System.out.println(errorMessage); 
            System.exit(1); //terminates the porgram after error
        }

    }
    private void updateKeyboardStatus(char letter, char color) {
        /*
            Changes the keyboard status after a guess.
        */
        int index = letter - 'A'; //convert letter to array index

        int currentPoints = getPointValue(keyboardStatus[index]); //whats the current color worth?
        int newPoints = getPointValue(color); //whats the new color worth?

        if (newPoints > currentPoints) {
            keyboardStatus[index] = color; //pick the higher one
        }
    }

    private int getPointValue(char color) {
        /*
            Helper method for updateKeyboardStatus.
        */
    switch (color) {
        case 'G': return 3; //hierarchy to determine colors
        case 'Y': return 2; 
        case 'K': return 1;
        case 'W': return 0;
        default: return -1;
        }
    }

    public boolean compareWord(String guess) {
        /*
            Compares two words to one another. Subsequently changes the color.
        */
        guesses[attempts] = guess; //store the guess

        //convert for comparison
        guess = guess.toUpperCase();
        String secret = chosenWordle.toUpperCase(); 

        char [] result = new char[5]; //stores G,Y,K
        boolean [] usedInSecret = new boolean[5];

        for (int i = 0; i < 5; i++ ) { //first pass to find green letters
            if (guess.charAt(i) == secret.charAt(i)) {
                result[i] = 'G';
                usedInSecret[i] = true;
                updateKeyboardStatus(guess.charAt(i), 'G');
            }
        }

        for (int i = 0; i < 5; i++) { //find yellow letters
            if (result[i] == 'G') continue;  

            char guessLetter = guess.charAt(i);
            boolean found = false;

            for (int j = 0; j < 5; j++) {
                if (!usedInSecret[j] && secret.charAt(j) == guessLetter) {
                    found = true;
                    usedInSecret[j] = true;
                    result[i] = 'Y';
                    updateKeyboardStatus(guessLetter, 'Y');
                    break;
                }
            }
        
            if (!found) { //handle grey letters
                result[i] = 'K';
                updateKeyboardStatus(guessLetter, 'K');
            }
        }

        for (int i = 0; i < 5; i++) {
            guessColors[attempts][i] = result[i];
        }

        attempts++;
        return guess.equalsIgnoreCase(chosenWordle);

    }
    public void saveWordBank() throws FileNotFoundException {
        /*
            Saves the updated wordBank.
        */
        PrintWriter writer = new PrintWriter(fileName);

        for (String word : wordBank) {
            writer.println(word);
        }

        writer.close();
    }   
}
