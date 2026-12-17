package validation;

import model.Box;
import repository.ItemRepository;

public class BoxValidator extends Validation<Box> {
    private final ItemRepository itemRepository;

    public BoxValidator(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public void validate(Box box, String wagonID) {
        validateNotEmpty(box.getBoxID(), "boxId", null);
        validateNotEmpty(box.getContent() != null ? box.getContent().getSku() : null, "SKU", null);
        validatePositiveNumber(box.getQuantity(), "quantity", null);
        validateNotNull(box.getReceivedAt(), "receivedAt", null);
        if (box.getContent() == null || itemRepository.getBySku(box.getContent().getSku()) == null) {
            errorReporter.reportError("Unknown SKU '" +
                    (box.getContent() != null ? box.getContent().getSku() : "null") + "' in box: " + box.getBoxID() +
                    "(wagon: " + wagonID + ")");
        }
    }

    @Override
    public void validate(Box box) {

    }
}
