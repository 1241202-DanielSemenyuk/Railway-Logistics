package Utilities;

public class TestPhysics {
    public static void main(String[] args) {
        System.out.println("=== Physics Engine Verification ===");

        // Case 1: Standard Freight Train on Flat Track
        double dist = 10000; // 10 km
        double power = 4000 * 745.7; // 4000 HP -> Watts (~3 MW)
        double mass = 1000 * 1000; // 1000 tons
        double v0 = 0; // Stopped
        double limit = 80 / 3.6; // 80 km/h -> m/s

        double time = PhysicsEngine.calculateTravelTime(dist, power, mass, v0, limit, 0);
        System.out.printf("Case 1 (Flat, 10km, Start 0): %.2f seconds (Expected ~600-900s)\n", time);

        // Case 2: Uphill
        double timeUp = PhysicsEngine.calculateTravelTime(dist, power, mass, v0, limit, 1.0); // 1% grade
        System.out.printf("Case 2 (Uphill 1%%, 10km): %.2f seconds (Expected > Case 1)\n", timeUp);

        // Case 3: Downhill
        double timeDown = PhysicsEngine.calculateTravelTime(dist, power, mass, v0, limit, -1.0); // -1% grade
        System.out.printf("Case 3 (Downhill -1%%, 10km): %.2f seconds (Expected < Case 1, capped by speed limit)\n",
                timeDown);

        // Case 4: Already Moving
        double vInit = 50 / 3.6;
        double timeMov = PhysicsEngine.calculateTravelTime(dist, power, mass, vInit, limit, 0);
        System.out.printf("Case 4 (Moving 50km/h, Flat): %.2f seconds (Expected < Case 1)\n", timeMov);
    }
}
