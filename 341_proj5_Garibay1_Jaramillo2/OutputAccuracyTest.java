/**
 * OutputAccuracyTest.java
 *
 * Compares our output file against correct.txt line by line and reports
 * how accurate it is. Each file is read once, one line at a time.
 *
 * Two scores are reported:
 *   - Exact lines:  the whole line matches correct.txt
 *   - Values:       just the "Value: X" part matches (useful before
 *                   physical addresses are implemented)
 *
 * Usage:
 *  java OutputAccuracyTest                      (compares projectOut.txt to correct.txt)
 *  java OutputAccuracyTest ourFile.txt          (compares ourFile.txt to correct.txt)
 *  java OutputAccuracyTest ourFile.txt key.txt
 */

import java.io.*;

public class OutputAccuracyTest
{
    public static void main(String[] args) throws IOException {

        // Pick which files to compare
        String ourFile = "projectOut.txt";
        String correctFile = "correct.txt";
        if (args.length >= 1) {
            ourFile = args[0];
        }
        if (args.length >= 2) {
            correctFile = args[1];
        }

        BufferedReader ours = new BufferedReader(new FileReader(ourFile));
        BufferedReader correct = new BufferedReader(new FileReader(correctFile));

        int total = 0;
        int exactMatches = 0;
        int valueMatches = 0;
        int mismatchesShown = 0;

        // Compare the files one line at a time
        String expected = correct.readLine();
        while (expected != null) {
            String actual = ours.readLine();
            total++;

            if (actual == null) {
                actual = "<missing>";
            }

            if (actual.trim().equals(expected.trim())) {
                exactMatches++;
                valueMatches++;
            } else {
                if (getValue(actual).equals(getValue(expected))) {
                    valueMatches++;
                }

                // Only print the first 10 mismatches so the screen doesn't flood
                if (mismatchesShown < 10) {
                    System.out.println("Line " + total + " mismatch:");
                    System.out.println("  expected: " + expected);
                    System.out.println("  actual:   " + actual);
                    mismatchesShown++;
                }
            }

            expected = correct.readLine();
        }

        // Count any lines our file has past the end of correct.txt
        int extraLines = 0;
        while (ours.readLine() != null) {
            extraLines++;
        }
        if (extraLines > 0) {
            System.out.println("Our file has " + extraLines + " extra line(s) beyond correct.txt");
        }

        ours.close();
        correct.close();

        // Print the results
        System.out.println();
        System.out.println("Compared " + ourFile + " against " + correctFile);
        System.out.println("Exact lines: " + exactMatches + " / " + total + " (" + percent(exactMatches, total) + "%)");
        System.out.println("Values:      " + valueMatches + " / " + total + " (" + percent(valueMatches, total) + "%)");

        if (exactMatches == total) {
            System.out.println("RESULT: PASS");
        } else {
            System.out.println("RESULT: FAIL");
        }
    }

    // Returns the text after "Value:", or "" if the line has no value.
    private static String getValue(String line) {
        int position = line.lastIndexOf("Value:");
        if (position == -1) {
            return "";
        }
        return line.substring(position + 6).trim();
    }

    // Returns part/whole as a percentage rounded to 2 decimal places.
    private static double percent(int part, int whole) {
        if (whole == 0) {
            return 0.0;
        }
        double result = 100.0 * part / whole;
        return Math.round(result * 100) / 100.0;
    }
}
