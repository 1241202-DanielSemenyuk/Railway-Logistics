package importer;

import repository.Repository;
import validation.ErrorReporter;
import validation.Validation;

public class CSVProcessor<T> {
    private final Repository<T> repository;
    private final Validation<T> validation;
    private final int expectedColumns;
    private final ErrorReporter errorReporter;

    public CSVProcessor(Repository<T> repository, Validation<T> validation,
                        int expectedColumns, ErrorReporter errorReporter) {
        this.repository = repository;
        this.validation = validation;
        this.expectedColumns = expectedColumns;
        this.errorReporter = errorReporter;
    }

    public boolean processLine(String line, int lineNumber) {
        String[] parts = CSVSplitter.split(line, expectedColumns);

        // Validate column count first; if invalid, skip processing to avoid index errors
        validation.validateSize(parts, line, expectedColumns);
        if (parts.length != expectedColumns) {
            return false;
        }

        int errorsBefore = errorReporter.getErrors().size();

        T obj = repository.create(parts);
        validation.validate(obj);

        int errorsAfter = errorReporter.getErrors().size();
        if (errorsAfter > errorsBefore) {
            return false;
        }

        repository.add(obj);
        return true;
    }
}