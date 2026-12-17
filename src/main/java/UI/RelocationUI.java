package UI;

import Controller.RelocationController;

public class RelocationUI {
    private final RelocationController controller;

    public RelocationUI() {
        this.controller = new RelocationController();
    }

    public void run() {
        submitData();
    }

    public void submitData(){
        controller.relocateStock();
    }
}

