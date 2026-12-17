package model.RollingStock;

public final class Bogies {

    private String configuration;
    private int bogiesNum;

    public Bogies(String configuration, int bogiesNum) {
        this.configuration = configuration;
        this.bogiesNum = bogiesNum;
    }

    public String getConfiguration() {
        return configuration;
    }
    public int getBogiesNum() {
        return bogiesNum;
    }

    @Override
    public String toString() {
        return """
           Bogies:
           \tConfiguration : %s
           \tNumber        : %d
           """.formatted(configuration, bogiesNum);
    }

}
