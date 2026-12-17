package Utilities;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Utility {


    /**
     * Validates if a string represents a valid selection input(>= 0).
     *
     * @param input the string to validate
     * @return true if it's a valid non-negative integer, false otherwise.
     */
    public static boolean isValidInput(String input) {
        if (input == null) return false;
        try {
            int value = Integer.parseInt(input.trim());
            return value >= 0;
        } catch (Exception e){
            System.out.println("Invalid input. Try again.");
            return false;
        }
    }

    /**
     * Validates if a string represents a valid double.
     */
    public static boolean isValidDouble(String input) {
        if (input == null) return false;
        try {
            Double.parseDouble(input.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static public int readIntegerFromConsole(String prompt) {
        do {
            try {
                String input = readLineFromConsole(prompt);

                String out = input.trim();

                if (out.isEmpty()) {
                    throw new NumberFormatException();
                }

                int value = Integer.parseInt(out);

                return value;
            } catch (Exception ex){
                System.out.println("Invalid input. Try again.");
            }
        } while (true);
    }

    static public double readDoubleFromConsole(String prompt) {
        do {
            try {
                String input = readLineFromConsole(prompt);
                double value = Double.parseDouble(input);

                return value;
            }catch (Exception ex){
                System.out.println("Invalid input. Try again.");
            }
        }while (true);
    }

    static public String readLineFromConsole(String prompt) {
        try {
            System.out.print("\n" + prompt);

            InputStreamReader converter = new InputStreamReader(System.in);
            BufferedReader in = new BufferedReader(converter);

            return in.readLine();
        } catch (Exception e) {
            System.err.println("Error: Invalid input. Try again.");
            return null;
        }
    }

}
