package UI;

import Controller.StationManagerController;
import DTO.RadiusSearchResultDTO;
import DTO.StationDTO;
import Utilities.Utility;
import graph.RailNetwork;

import java.io.IOException;
import java.util.List;

public class BelgiumRailwayUI implements Runnable {


    private final DirectPlanUpgradeUI directPlanUpgradeUI;

    public BelgiumRailwayUI() throws IOException {
        directPlanUpgradeUI = new DirectPlanUpgradeUI();
    }

    @Override
    public void run() {

        while (true) {

            try{
                System.out.println("\n=== Belgium Railway ===");
                System.out.println("1 - Directed Line Upgrade Plan");
                System.out.println("0 - Back");

                int option = Utility.readIntegerFromConsole("Option: ");

                switch (option) {

                    case 1 : {
                        directPlanUpgradeUI.run();
                        break;
                    }
                    case 0 : {
                        System.out.println("Returning...");
                        return;
                    }

                    default : {
                        System.out.println("Invalid option.");
                        break;
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
                System.out.println("No results found.");
            }


        }
    }


}
