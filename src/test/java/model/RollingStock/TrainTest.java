package model.RollingStock;

import model.RailwaySystem.Line;
import model.RailwaySystem.Segment;
import model.RollingStock.RollingStockModel.LocomotiveModel.ElectricLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.DieselLocomotiveModel;
import model.RollingStock.RollingStockModel.WagonModel.WagonModel;
// removed unused import
import model.RollingStock.RollingStockModel.WagonModel.WagonType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrainTest {

        // ------------------------
        // Helpers
        // ------------------------
        private Locomotive makeElectricLocomotive(String number, double weight, double speed, List<Double> gauges) {
                ElectricLocomotiveModel model = new ElectricLocomotiveModel(
                                20, 3, 4, "Maker", "EModel",
                                weight, 200, 2, "Bo-Bo",
                                gauges, speed, 100, 5000, 25, 50);
                return new Locomotive(number, model, 1, "VAT123");
        }

        private Locomotive makeDieselLocomotive(String number, double weight, double speed, List<Double> gauges,
                        double fuel) {
                DieselLocomotiveModel model = new DieselLocomotiveModel(
                                20, 3, 4, "Maker", "DModel",
                                weight, 180, 2, "Bo-Bo",
                                gauges, speed, 100, 4000, fuel);
                return new Locomotive(number, model, 1, "VAT123");
        }

        private Wagon makeWagon(String number, double weight) {
                WagonModel model = new WagonModel(
                                10, 3, 4, "Maker", "WModel",
                                weight, 120, 2, "Bo-Bo", List.of(1435.0),
                                5, 50, 70, WagonType.CEREAL_WAGON);
                return new Wagon(number, model, 1, "VAT123");
        }

        private int segmentIdCounter = 1;

        private Segment makeSegment(double length, int tracks, double maxWeight, boolean electric) {
                return new Segment(segmentIdCounter++, length, tracks, maxWeight, electric);
        }

        private Line makeLine(String name, double gauge, Segment... segments) {
                return new Line(name, "VAT123", gauge, List.of(segments), 1);
        }

        // ------------------------
        // TESTS
        // ------------------------

        @Test
        void testTrainCanTravelMultipleLocosAndWagons() {
                Train train = new Train(
                                1,
                                List.of(
                                                makeElectricLocomotive("E1", 50, 80, List.of(1435.0, 1000.0)),
                                                makeDieselLocomotive("D1", 60, 60, List.of(1435.0), 5000)),
                                List.of(
                                                new Freight(0, 1, 1, new java.util.Date(), 1,
                                                                List.of(makeWagon("W1", 30), makeWagon("W2", 20)))),
                                100.0);

                Segment s1 = makeSegment(100, 2, 200000, true);
                Segment s2 = makeSegment(50, 1, 180000, true);
                Line line = makeLine("MainLine", 1435.0, s1, s2);

                assertTrue(train.canTravel(line));
                assertEquals(120, train.getOperationalSpeed(s1));
        }

        @Test
        void testTrainCannotTravelWrongGauge() {
                Train train = new Train(
                                2,
                                List.of(makeElectricLocomotive("E1", 50, 80, List.of(1000.0))),
                                List.of(
                                                new Freight(0, 1, 1, new java.util.Date(), 1,
                                                                List.of(makeWagon("W1", 30)))),
                                100.0);

                Segment s1 = makeSegment(50, 1, 50000, true);
                Line line = makeLine("LineX", 1435.0, s1);

                assertFalse(train.canTravel(line));
        }

        @Test
        void testTrainWeightLimitExceeded() {
                Train train = new Train(
                                3,
                                List.of(makeElectricLocomotive("E1", 100, 80, List.of(1435.0))),
                                List.of(
                                                new Freight(0, 1, 1, new java.util.Date(), 1,
                                                                List.of(makeWagon("W1", 50)))),
                                100.0);

                Segment s1 = makeSegment(50, 1, 1000, true);
                Line line = makeLine("LineY", 1435.0, s1);

                assertFalse(train.canTravel(line));
        }

        @Test
        void testTrainWithoutLocomotive() {
                Train train = new Train(
                                4,
                                List.of(),
                                List.of(
                                                new Freight(0, 1, 1, new java.util.Date(), 1,
                                                                List.of(makeWagon("W1", 10)))),
                                100.0);

                Segment s1 = makeSegment(20, 1, 20000, true);
                Line line = makeLine("NoLocos", 1435.0, s1);

                assertFalse(train.canTravel(line));
                assertEquals(0, train.getOperationalSpeed(s1));
        }

        @Test
        void testTrainEmpty() {
                Train train = new Train(5, List.of(), List.of(), 100.0);

                Segment s1 = makeSegment(10, 1, 10000, true);
                Line line = makeLine("Empty", 1435.0, s1);

                assertFalse(train.canTravel(line));
                assertEquals(0, train.getOperationalSpeed(s1));
        }

        @Test
        void testGaugeIntersectionMultipleLocos() {
                Train train = new Train(
                                6,
                                List.of(
                                                makeElectricLocomotive("E1", 10, 40, List.of(1435.0, 1000.0)),
                                                makeElectricLocomotive("E2", 10, 40, List.of(1435.0))),
                                List.of(),
                                100.0);

                Segment s1 = makeSegment(10, 1, 50000, true);
                Line lineRight = makeLine("GaugeRight", 1435.0, s1);
                Line lineWrong = makeLine("GaugeWrong", 1000.0, s1);

                assertTrue(train.canTravel(lineRight));
                assertFalse(train.canTravel(lineWrong));
        }
}
