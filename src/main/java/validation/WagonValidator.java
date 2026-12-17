package validation;

import model.Wagon;
import model.Box;
import repository.ItemRepository;

public class WagonValidator extends Validation<Wagon> {
    private final ItemRepository itemRepository;
    private final BoxValidator boxValidator;

    public WagonValidator(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
        this.boxValidator = new BoxValidator(itemRepository);
    }

    @Override
    public void setErrorReporter(ErrorReporter errorReporter) {
        super.setErrorReporter(errorReporter);
        this.boxValidator.setErrorReporter(errorReporter);
    }

    @Override
    public void validate(Wagon wagon) {
        validateNotEmpty(wagon.getWagonId(), "wagonId", wagon.getWagonId());

        if (!wagon.getWagonId().matches("WGN\\d{3}")) {
            errorReporter.reportError(
                String.format("Invalid wagonId format: %s (expected format: WGN###)", wagon.getWagonId())
            );
        }

        for (Box box : wagon.getBoxes().values()) {
            boxValidator.validate(box, wagon.getWagonId());
        }
    }
}
