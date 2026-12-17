package importer;

import repository.Repository;
import validation.CSVColumns;
import validation.ErrorReporter;
import validation.Validation;

import java.io.IOException;
import java.util.List;

public class CSVImporter<T> {
    private final CSVReader reader;
    private final CSVProcessor<T> processor;
    private final ErrorReporter errorReporter = new ErrorReporter();
    private final String filePath;
    private final Validation<T> validation;

    public CSVImporter(CSVColumns csvColumns) {
        this.filePath = csvColumns.getFilePath();
        Repository<T> repository = (Repository<T>) csvColumns.getRepository();
        this.validation = (Validation<T>) csvColumns.getValidator();
        int columns = csvColumns.getExpectedColumns();

        this.reader = new CSVReader(filePath);
        validation.setErrorReporter(errorReporter);
        this.processor = new CSVProcessor<>(repository, validation, columns, errorReporter);
    }

    public void loadFile() {
        int successCount = 0;

        System.out.println("Loading file: " + filePath);

        try {
            List<String> lines = reader.readLines();

            for (int i = 0; i < lines.size(); i++) {
                if (processor.processLine(lines.get(i), i + 2)) { // +2 because we skip header and 0-indexing
                    successCount++;
                }
            }

            System.out.println("Successfully loaded " + successCount + " records from " + filePath);

        } catch (IOException e) {
            errorReporter.reportError("Error reading file " + filePath + ": " + e.getMessage());
        }

        errorReporter.printSummary();
    }
}