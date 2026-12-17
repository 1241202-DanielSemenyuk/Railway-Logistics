package model.RailwaySystem.Facility;

public abstract class Facility {

    protected final String name;
    protected final boolean isIntermodal;

    public Facility(String name) {
        this.name = name;
        this.isIntermodal = false;
    }

    public Facility(String name, boolean isIntermodal) {
        this.name = name;
        this.isIntermodal = isIntermodal;
    }

    public String getName() {
        return name;
    }

    public boolean isIntermodal() {
        return isIntermodal;
    }

}
