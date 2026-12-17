package validation;

import model.Bay;
import model.Warehouse;

public class WarehouseValidator extends Validation<Warehouse> {
    private final BayValidator bayValidator = new BayValidator();

    @Override
    public void setErrorReporter(ErrorReporter errorReporter) {
        super.setErrorReporter(errorReporter);
        bayValidator.setErrorReporter(errorReporter);
    }

    @Override
    public void validate(Warehouse warehouse) {
        if (!validateNotEmpty(warehouse.getWarehouseID(), "warehouseId", warehouse.getWarehouseID())) return;

        if (warehouse.getBays() == null || warehouse.getBays().isEmpty()) {
            errorReporter.reportError("Warehouse '" + warehouse.getWarehouseID() + "' must have at least one aisle.");
            return;
        }
        warehouse.getBays().forEach(bayValidator::validate);
    }
}
