package model.RollingStock.RollingStockModel.WagonModel;

public enum WagonType {

        CEREAL_WAGON("Cereal Wagon"),
        COVERED_WAGON_WITH_SLIDING_DOOR("Covered wagon with sliding door"),
        WOOD_WAGON("Wood Wagon"),
        CONTAINER_WAGON("Container wagon (max 40'' HC)");

        final String wagonType;

        WagonType(String type){
            this.wagonType = type;
        }

        @Override
    public String toString(){
            return this.wagonType;
        }
}
