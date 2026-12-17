package UI;

import Controller.WagonUnloadingController;
import Utilities.Utility;

import java.util.List;
import java.util.Scanner;

public class WagonUnloadingUI {
    private final WagonUnloadingController controller;

    public WagonUnloadingUI(){
        this.controller = new WagonUnloadingController();
    }

    public void run(){
        submitData();

    }
    public void submitData(){

        controller.unloadCargo();

    }
}

