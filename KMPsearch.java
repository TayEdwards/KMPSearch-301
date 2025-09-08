import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.TreeSet;

public class KMPsearch {

    public static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
                
        if(args.length == 0){
            System.out.println("Please enter pattern string");
            return;
        }
        byte[] pattern = args[0].getBytes(); // transfer string into bytes
        int[][] skiptable = createSkiptable(pattern); //create skip table

        //print out our skip table if just the pattern name
        if(args.length == 1){
            printSkipTable(pattern,skiptable);
        }else{
            String fileName = args[1];
            printSkipTable(pattern, skiptable);
            System.out.println(" ");
            readInFile(pattern, fileName, skiptable);
        }
    }

    /**
     * Read in file but into bytes cause im dumb and wanted to do it this which made it harder on myself.
     * @param pattern what we searching for
     * @param fileName name of file
     * @param skiptable created skip table
     */
    public static void readInFile(byte[] pattern, String fileName, int[][] skiptable) {
        byte[] buffer = new byte[BUFFER_SIZE];
        int index = 0;
        int n;
        //char[] text = new char[BUFFER_SIZE];
        //file reader instead of input stream
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            while ((n = reader.read()) != -1) {
                // SKIP!
                if (n == '\r') {
                    continue;
                }
                if (n == '\n') {
                    byte[] sentence = new byte[index]; //index starting at 0;
                    System.arraycopy(buffer, 0, sentence,0, index); //buffer into sentence
                    //printBufferString(sentence);
                    matchBytes(sentence, pattern, skiptable);
                    index = 0; //reset index back to start position
                }else{
                    if(index >= BUFFER_SIZE){
                        System.out.println("Increase our buffer size its not big enough");
                        break;
                    }
                }
                buffer[index++] = (byte) n; //add the byte to the buffer at the index poistion
            }

            //last sentence
            if(index > 0){
                byte[] sentence = new byte[index];
                System.arraycopy(buffer, 0, sentence, 0, index);
                matchBytes(sentence, pattern, skiptable);
            }
        } catch (IOException e) {
            System.out.println("Error in read in file method: " + e);
        }
    }

    /**
     * Creating out skip table 2d array (mahi man himself)
     * @param pattern current pattern we are searching for
     * @return returning our skip table
     */
    public static int[][] createSkiptable(byte[] pattern){
        int ASCII = 256;
        int M = pattern.length;
        int[][] skiptable = new int[ASCII][M];

        //create the LPS
        int[] lps = new int[M];
        for (int currentPos = 1, j = 0; currentPos < M; currentPos++) {
            while (j > 0 && pattern[currentPos] != pattern[j]) {
                j = lps[j - 1];
            }
            if (pattern[currentPos] == pattern[j]) {
                j++;
            }
            lps[currentPos] = j;
        }

        //create skip table
        for (int j = 0; j < M; j++) {
            for (int k = 0; k < ASCII; k++) {
                if (j > 0 && k != (pattern[j] & 0xFF)) {
                    skiptable[k][j] = skiptable[k][lps[j - 1]];
                } else {
                    //if we match we need to move j + 1 else we restart from 0
                    skiptable[k][j] = (k == (pattern[j] & 0xFF)) ? j + 1 : 0;
                }
            }
        }

        return skiptable;
    }

    /**
     * Our match function
     * @param text
     * @param pattern
     * @param skipTable
     */
    public static void matchBytes(byte[] text, byte[] pattern, int[][] skipTable){
        int patternMatch = 0;
        int M = pattern.length;

        for(int i = 0; i < text.length; i++){
            patternMatch = skipTable[text[i] & 0xFF][patternMatch];
            //if its a match then we successful wrap it up!
            if(patternMatch == M){
                //System.out.println("current location " + k);
                System.out.println((i - M + 1) + " " + new String(text).trim());
                return;
            }
        }
    }

    /**
     * dude i made this way harder then it needed to be making it bytes..
     * Print our skiptable i got it working was just printing out 0s before
     * @param pattern current pattern we trying to get
     * @param skiptable
     */
    public static void printSkipTable(byte[] pattern, int[][] skiptable){
        int M = pattern.length;

        //remove the duped letters.
        TreeSet<Character> alphabet = new TreeSet<>();

        //add our pattern into the treeset
        for(byte bytes : pattern){
            alphabet.add((char) bytes);
        }

        //columns
        System.out.print("* ");
        for(int i = 0; i < M; i++){
            System.out.print((char) pattern[i] + ",");
        }
        System.out.println(" ");

        //rows only with letters
        for (Character character : alphabet) {
            System.out.print(character + ",");
            for(int j = 0; j < M; j++){
                //how much we have to skip by
                System.out.print((j + 1 - skiptable[character & 0xFF][j]) + ",");
            }
            System.out.println(" ");
        }

        //anything not in the pattern just increase by 1 haha (unsure if this always going to be right)
        System.out.print("* ");
        for(int i = 1; i <= M; i++){
            System.out.print(i + ",");
        }
    }
}
