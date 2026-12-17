package validation;

import model.Bay;

public class BayValidator extends Validation<Bay> {
    @Override
    public void validate(Bay bay) {
        validatePositiveNumber(bay.getBayNumber(), "bay", bay.toString());
        validatePositiveNumber(bay.getCapacityBoxes(), "capacityBoxes", bay.toString());
    }
}