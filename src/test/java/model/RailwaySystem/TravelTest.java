package model.RailwaySystem;

import model.RollingStock.Locomotive;
import model.RollingStock.RollingStockModel.LocomotiveModel.ElectricLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.DieselLocomotiveModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TravelTest {

    @Test
    void calculateTimeTravelWithElectric() {
        Segment s1 = new Segment(1, 2618, 4, 8000, false);
        Segment s2 = new Segment(2, 29003, 2, 8000, true);
        Segment s3 = new Segment(3, 10000, 2, 8000, true);

        Line l1 = new Line("IP", 1668, 1, "Ramal São Bento - Campanhã");
        l1.addSegment(s1);
        l1.addSegment(s2);
        l1.addSegment(s3);

        List<Double> gauges = List.of(1668.0, 1990.0);

        ElectricLocomotiveModel model1 = new ElectricLocomotiveModel(
                19.2, 4, 4.375, "Siemens", "Eurosprinter",
                37, 220, 2, "Bo-Bo", gauges, 70, 300, 220, 25, 50);

        Locomotive loco = new Locomotive("1234", model1, 1, "PT123456789");

        assertEquals(0, Travel.calculateTimeTravel(loco, l1));
    }

    @Test
    void calculateTimeTravelWithElectricButAStop() {
        Segment s1 = new Segment(1, 2618, 4, 8000, false);
        Segment s2 = new Segment(2, 29003, 2, 8000, true);
        Segment s3 = new Segment(3, 10000, 2, 8000, true);

        Line l1 = new Line("IP", 1668, 1, "Ramal São Bento - Campanhã");
        l1.addSegment(s1);
        l1.addSegment(s2);
        l1.addSegment(s3);

        List<Double> gauges = List.of(1668.0, 1990.0);

        ElectricLocomotiveModel model1 = new ElectricLocomotiveModel(
                19.2, 4, 4.375, "Siemens", "Eurosprinter",
                37, 220, 2, "Bo-Bo", gauges, 70, 300, 220, 25, 50);

        Locomotive loco = new Locomotive("1235", model1, 1, "PT123456789");

        assertEquals(0, Travel.calculateTimeTravel(loco, l1));
    }

    @Test
    void calculateTimeTravelWithDiesel() {
        Segment s1 = new Segment(1, 2618, 4, 8000, false);
        Segment s2 = new Segment(2, 29003, 2, 8000, true);
        Segment s3 = new Segment(3, 10000, 2, 8000, true);

        Line l1 = new Line("IP", 1668, 1, "Ramal São Bento - Campanhã");
        l1.addSegment(s1);
        l1.addSegment(s2);
        l1.addSegment(s3);

        List<Double> gauges = List.of(1668.0, 1990.0);

        DieselLocomotiveModel model1 = new DieselLocomotiveModel(
                19.2, 4, 4.375, "Siemens", "Eurosprinter",
                37, 220, 2, "Bo-Bo", gauges, 70, 300, 220, 25);

        Locomotive loco = new Locomotive("1236", model1, 1, "PT123456789");

        assertEquals(0, Travel.calculateTimeTravel(loco, l1));
    }

    @Test
    void calculateTimeTravelWithElectricAboveWeight() {
        Segment s1 = new Segment(1, 2618, 4, 8000, false);
        Segment s2 = new Segment(2, 29003, 2, 8000, true);
        Segment s3 = new Segment(3, 10000, 2, 8000, true);

        Line l1 = new Line("IP", 1668, 1, "Ramal São Bento - Campanhã");
        l1.addSegment(s1);
        l1.addSegment(s2);
        l1.addSegment(s3);

        List<Double> gauges = List.of(1668.0, 1990.0);

        ElectricLocomotiveModel model1 = new ElectricLocomotiveModel(
                19.2, 4, 4.375, "Siemens", "Eurosprinter",
                87, 220, 2, "Bo-Bo", gauges, 70, 300, 220, 25, 50);

        Locomotive loco = new Locomotive("1237", model1, 1, "PT123456789");

        assertEquals(0, Travel.calculateTimeTravel(loco, l1));
    }
}
