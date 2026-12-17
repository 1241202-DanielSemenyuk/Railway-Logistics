package validation;

import model.Wagon;
import model.Box;
import repository.WagonRepository;

import java.util.HashSet;
import java.util.Set;

public class CrossEntityValidator {
    private static final ErrorReporter errorReporter = new ErrorReporter();

    public static void validateUniqueBoxIds() {
        WagonRepository wagonRepo = WagonRepository.getInstance();
        Set<String> boxIds = new HashSet<>();

        for (Wagon wagon : wagonRepo.getAllWagons().values()) {
            for (Box box : wagon.getBoxes().values()){

                String boxId = box.getBoxID();
                if (boxIds.contains(boxId)) {
                    errorReporter.reportError("Duplicate boxId found: " + boxId);
                } else {
                    boxIds.add(boxId);
                }
            }
        }
    }

    public static void validateAll() {
        System.out.println("\n=== Running Cross-Entity Validations ===");
        validateUniqueBoxIds();
        errorReporter.printSummary();
    }
}