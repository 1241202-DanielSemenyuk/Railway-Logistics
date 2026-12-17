package validation;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ErrorReporter {
    private static final Logger LOGGER = Logger.getLogger(ErrorReporter.class.getName());
    private final List<String> errors = new ArrayList<>();

    public void reportError (String error){
        errors.add(error);
        LOGGER.log(Level.WARNING, error);
    }

    public List<String> getErrors(){
        return new ArrayList<>(errors);
    }

    public boolean hasErrors(){
        return !errors.isEmpty();
    }

    public void printSummary() {
        if(errors.isEmpty()){
            System.out.println("No validation errors found.");
            return;
        }

        System.out.println("\n===== VALIDATION ERROR SUMMARY =====");
        System.out.println("Total errors: " + errors.size());
        for(int i = 0; i < errors.size(); i++){
            System.out.println((i+1) + ". " + errors.get(i));
        }
        System.out.println("====================================\n");
    }
}
