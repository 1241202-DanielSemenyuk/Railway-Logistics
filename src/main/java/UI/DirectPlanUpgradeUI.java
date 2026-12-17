package UI;

import Controller.CalculateDistanceController;
import DTO.LocomotiveDTO;
import graph.*;
import model.RailwaySystem.Facility.Facility;

import java.io.IOException;
import java.util.*;

public class DirectPlanUpgradeUI implements Runnable {



    public DirectPlanUpgradeUI() {

    }

    @Override
    public void run() {
        RailNetwork network = RailNetwork.getInstance();
        printPlanResult((MapGraph<Station, Line>) network.getDirectedGraph(),network.directedUpgradePlan());
    }

    private void printPlanResult(MapGraph<Station, Line> directedGraph, PlanResult result) {
        if (!result.hasCycles()) {
            System.out.println("--- Station Upgrade Plan (No Cycles Detected) ---");
            int counter = 1;
            for (Station s : result.getTopologicalOrder()) {
                System.out.println(counter++ + ": " + s.getName());
            }
        } else {
            System.out.println("### WARNING: Cycles detected in dependencies! ###");
            int compId = 1;
            for (Set<Station> cycle : result.getCycles()) {
                System.out.println(" Cycle component " + compId++ + ":");
                for (Station s : cycle) {
                    System.out.println("   - " + s.getName());
                }
                System.out.println(" Links inside this component:");
                for (Station s : cycle) {
                    for (Edge<Station, Line> e : directedGraph.outgoingEdges(s)) {
                        if (cycle.contains(e.getVDest())) {
                            System.out.println("\t" + e.getVOrig() + " -> " + e.getVDest());
                        }
                    }
                }
            }
        }
    }


}
