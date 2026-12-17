package validation;

import model.Item;

import java.util.Set;

public class ItemValidator extends Validation<Item> {
    @Override
    public void validate(Item item) {
        // required
        validateNotEmpty(item.getSku(), "SKU", item.getSku());
        validateNotEmpty(item.getName(), "name", item.getSku());
        validateNotEmpty(item.getCategory(), "category", item.getSku());
        validateNotEmpty(item.getUnit(), "unit", item.getSku());
        // positive
        validatePositiveDouble(item.getVolume(), "volume", item.getSku());
        validatePositiveDouble(item.getUnitWeight(), "unitWeight", item.getSku());

    }
}
