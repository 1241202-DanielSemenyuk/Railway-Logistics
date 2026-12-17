package validation;

import model.Return;
import repository.ItemRepository;
import repository.Repository;

/**
 * The type Return validator.
 */
public class ReturnValidator extends Validation<Return> {
    private final ItemRepository itemRepository;

    /**
     * Instantiates a new Return validator.
     *
     * @param itemRepository the item repository
     */
    public ReturnValidator(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public void validate(Return returnObj) {
        //required
        validateNotEmpty(returnObj.getReturnId(), "returnId", returnObj.getReturnId());
        if (!returnObj.getReturnId().matches("^RET\\d{5}$")) {
            errorReporter.reportError("Invalid return ID: " + returnObj.getReturnId());
        }
        validateNotEmpty(returnObj.getSku(), "SKU", returnObj.getReturnId());
        if(!returnObj.getSku().matches("^SKU\\d{4}$")){
            errorReporter.reportError("Invalid SKU: " + returnObj.getSku());
        }
        validateNotEmpty(returnObj.getReason(), "reason", returnObj.getReturnId());
        //positive
        validatePositiveNumber(returnObj.getQty(), "quantity", returnObj.getReturnId());
        // not null
        validateNotNull(returnObj.getDate(), "date", returnObj.getReturnId());
        // exists
        if (itemRepository.getItem(returnObj.getSku()) == null) {
            errorReporter.reportError("Unknown SKU '" + returnObj.getSku() + "' in return: " + returnObj.getReturnId());
        }
        //valid reason
        String reason = returnObj.getReason().toLowerCase().replace("-", " ");
        if (!reason.equals("customer remorse") && !reason.equals("damaged") &&
                !reason.equals("expired") && !reason.equals("cycle count")) {
            errorReporter.reportError("Invalid reason '" + returnObj.getReason() + "' in return: " + returnObj.getReturnId() +
                    ". Must be one of: 'customer remorse', 'damaged', 'expired', 'cycle count'");
        }
    }
}
