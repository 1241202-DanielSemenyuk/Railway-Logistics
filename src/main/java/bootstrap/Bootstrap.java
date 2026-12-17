package bootstrap;

import importer.CSVImporter;
import model.*;
import model.RailwaySystem.Line;
import model.RailwaySystem.RailwayMap;
import model.RailwaySystem.Segment;
import spatialQuerying.SpatialStation;
import model.RollingStock.RollingStockModel.LocomotiveModel.DieselLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.ElectricLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;
import repository.*;
import validation.CSVColumns;
import validation.CrossEntityValidator;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import databaseMngt.DatabaseConnection;
import databaseMngt.SQLFileExecutor;

/**
 * Bootstrap class to initialize and load all application data.
 */
public class Bootstrap {

        public void run() throws IOException {

                System.out.println("Starting data import and validation...");
                loadData();
                loadRailwayData();

                System.out.println("Data import and validation completed.");

                loadDatabaseGraph();

        }

        private void initDatabase() throws SQLException, IOException {
                System.out.println("Executing SQL Scripts...");
                String scriptPath = "src/main/java/databaseMngt/scripts/freight_operations.sql";
                try (Connection conn = DatabaseConnection.getConnection()) {
                        SQLFileExecutor.executePLSQLScript(conn, scriptPath);
                        System.out.println("SQL Script executed successfully: " + scriptPath);
                }
        }

        public void loadDatabaseGraph() {
                System.out.println("Initializing Database...");
                try {
                        initDatabase();
                } catch (SQLException | IOException e) {
                        System.err.println("Failed to initialize database: " + e.getMessage());
                        e.printStackTrace();
                }
        }

        public void loadData() {
                System.out.println("\n=== Loading Warehouses and Bays ===");
                CSVImporter<Warehouse> warehouseImporter = new CSVImporter<>(CSVColumns.WAREHOUSE);
                warehouseImporter.loadFile();

                // WarehouseRepository.getInstance().list();

                System.out.println("\n=== Loading Items ===");
                CSVImporter<Item> itemImporter = new CSVImporter<>(CSVColumns.ITEM);
                itemImporter.loadFile();

                System.out.println("\n=== Loading Orders ===");
                CSVImporter<Order> orderImporter = new CSVImporter<>(CSVColumns.ORDER);
                orderImporter.loadFile();

                System.out.println("\n=== Loading Order Lines ===");
                CSVImporter<OrderLine> orderLineImporter = new CSVImporter<>(CSVColumns.ORDER_LINES);
                orderLineImporter.loadFile();

                System.out.println("\n=== Loading Wagons ===");
                CSVImporter<Wagon> wagonImporter = new CSVImporter<>(CSVColumns.WAGON);
                wagonImporter.loadFile();

                // WagonRepository.getInstance().list();

                System.out.println("\n=== Loading Returns ===");
                CSVImporter<Return> returnImporter = new CSVImporter<>(CSVColumns.RETURN);
                returnImporter.loadFile();

                System.out.println("\n=== Loading Stations ===");
                CSVImporter<SpatialStation> stationImporter = new CSVImporter<>(CSVColumns.STATIONS_EUROPE);
                stationImporter.loadFile();

                CrossEntityValidator.validateAll();
        }

        // Based on the dataset from the .csv
        private void loadRailwayData() {
                // ----------------------------------------------------------------
                // 1. CRIAÇÃO DAS LINHAS (Baseado em Line.csv)
                // ----------------------------------------------------------------
                // Minho Line (Main Branch)
                Line l1 = new Line("IP", 1668, 1, "Ramal São Bento - Campanhã");
                Line l2 = new Line("IP", 1668, 2, "Ramal Campanhã - Contumil"); // Nota: CSV ID 2 liga a Contumil
                Line l3 = new Line("IP", 1668, 3, "Ramal Contumil - Nine");
                Line l4 = new Line("IP", 1668, 4, "Ramal Nine - Barcelos");
                Line l5 = new Line("IP", 1668, 5, "Ramal Barcelos - Darque");
                Line l6 = new Line("IP", 1668, 6, "Ramal Darque - Viana");
                Line l7 = new Line("IP", 1668, 7, "Ramal Viana - Caminha");
                Line l8 = new Line("IP", 1668, 8, "Ramal Caminha - Torre");
                Line l9 = new Line("IP", 1668, 9, "Ramal Torre - Valença");

                // Leixões Branch (Freight)
                Line l21 = new Line("IP", 1668, 21, "Ramal Contumil - São Gemil");
                Line l22 = new Line("IP", 1668, 22, "Ramal São Gemil - São Mamede de Infesta");
                Line l23 = new Line("IP", 1668, 23, "Ramal São Mamede de Infesta - Leça do Balio");
                Line l24 = new Line("IP", 1668, 24, "Ramal Leça do Balio - Leixões");

                // ----------------------------------------------------------------
                // 2. CRIAÇÃO E ATRIBUIÇÃO DE SEGMENTOS (Baseado em Segment.csv)
                // Constructor assumido: Segment(length, numTracks, maxWeight, electrified)
                // ----------------------------------------------------------------

                // Line 1: São Bento - Campanhã
                l1.addSegment(new Segment(1, 2618, 4, 8000, true)); // Seg ID 1

                // Line 2: Campanhã - Contumil
                l2.addSegment(new Segment(3, 2443, 4, 8000, true)); // Seg ID 3

                // Line 3: Contumil - Nine
                l3.addSegment(new Segment(10, 26560, 2, 8000, true)); // Seg ID 10
                l3.addSegment(new Segment(11, 10000, 2, 8000, true)); // Seg ID 11

                // Line 4: Nine - Barcelos
                l4.addSegment(new Segment(15, 5286, 2, 8000, true)); // Seg ID 15
                l4.addSegment(new Segment(16, 6000, 2, 8000, true)); // Seg ID 16

                // Line 5: Barcelos - Darque
                l5.addSegment(new Segment(14, 10387, 2, 8000, true)); // Seg ID 14
                l5.addSegment(new Segment(12, 12000, 2, 8000, true)); // Seg ID 12
                l5.addSegment(new Segment(13, 3100, 2, 8000, true)); // Seg ID 13

                // Line 6: Darque - Viana (Peso menor aqui: 6400)
                l6.addSegment(new Segment(20, 4890, 2, 6400, true)); // Seg ID 20

                // Line 7: Viana - Caminha (Linha simples a partir daqui na maioria)
                l7.addSegment(new Segment(18, 6000, 1, 8000, true)); // Seg ID 18
                l7.addSegment(new Segment(21, 5000, 1, 8000, true, 2000, 864)); // Seg ID 21
                l7.addSegment(new Segment(22, 12000, 1, 8000, true)); // Seg ID 22

                // Line 8: Caminha - Torre
                l8.addSegment(new Segment(25, 20829, 1, 8000, true, 1100, 266)); // Seg ID 25

                // Line 9: Torre - Valença
                l9.addSegment(new Segment(26, 4264, 1, 8000, true)); // Seg ID 26

                // --- Leixões Branch Segments ---
                l21.addSegment(new Segment(30, 3883, 2, 8000, true)); // Seg ID 30

                l22.addSegment(new Segment(31, 1174, 2, 8400, true)); // Seg ID 31 (Peso maior: 8400)
                l22.addSegment(new Segment(32, 2534, 2, 8000, true)); // Seg ID 32

                l23.addSegment(new Segment(33, 1566, 2, 8000, true)); // Seg ID 33
                l23.addSegment(new Segment(34, 1453, 2, 8000, true)); // Seg ID 34

                l24.addSegment(new Segment(35, 3597, 2, 8100, true)); // Seg ID 35 (Peso: 8100)
                l24.addSegment(new Segment(36, 4334, 2, 8000, true)); // Seg ID 36

                // ----------------------------------------------------------------
                // 3. DEFINIÇÃO DA TOPOLOGIA / LIGAÇÕES (Baseado em Line.csv Start/End)
                // ----------------------------------------------------------------
                FacilityRepository repo = FacilityRepository.getInstance();
                // Lista completa de estações extraída do Facility.csv necessária para o mapa
                String[] stations = {
                                "Porto São Bento", "Porto Campanhã", "Contumil", "Nine",
                                "Barcelos", "Darque", "Viana do Castelo", "Caminha",
                                "São Pedro da Torre", "Valença",
                                "São Gemil", "São Mamede de Infesta", "Leça do Balio", "Leixões"
                };

                for (String s : stations) {
                        repo.addFacility(s);
                }

                RailwayMap railwayMap = RailwayMap.getInstance(StationRepository.getInstance().getAllStations());

                // Minho Line Connections
                railwayMap.addConnection("Porto São Bento", "Porto Campanhã", l1);
                railwayMap.addConnection("Porto Campanhã", "Contumil", l2);
                railwayMap.addConnection("Contumil", "Nine", l3);
                railwayMap.addConnection("Nine", "Barcelos", l4);
                railwayMap.addConnection("Barcelos", "Darque", l5);
                railwayMap.addConnection("Darque", "Viana do Castelo", l6);
                railwayMap.addConnection("Viana do Castelo", "Caminha", l7);
                railwayMap.addConnection("Caminha", "São Pedro da Torre", l8);
                railwayMap.addConnection("São Pedro da Torre", "Valença", l9);

                // Leixões Branch Connections
                railwayMap.addConnection("Contumil", "São Gemil", l21);
                railwayMap.addConnection("São Gemil", "São Mamede de Infesta", l22);
                railwayMap.addConnection("São Mamede de Infesta", "Leça do Balio", l23);
                railwayMap.addConnection("Leça do Balio", "Leixões", l24);

                // ----------------------------------------------------------------
                // 4. MODELOS DE LOCOMOTIVAS (Baseado em Locomotive.csv)
                // Agrupando por Modelo único
                // ----------------------------------------------------------------
                List<Double> gauges = List.of(1668.0);
                LocomotiveModelRepository modelRepo = LocomotiveModelRepository.getInstance();

                // Modelo 1: Siemens Eurosprinter (Electric) - Rows 5621, 5623, 5630
                LocomotiveModel euroSprinter = new ElectricLocomotiveModel(
                                19.2, // Length
                                3.0, // Width (Assumido 3, CSV diz 3)
                                4.375, // Height
                                "Siemens", "Eurosprinter",
                                87, // Weight (t)
                                220, // Max Speed
                                2, // Num Bogies
                                "Bo-Bo",
                                gauges,
                                70, // Operational Speed (User code had this order)
                                300, // Traction
                                220, // Voltage (Parece alto, mas mantive estrutura do teu bootstrap)
                                25, // KV
                                50 // Hz
                );

                // Modelo 2: Sorefame - Alsthom CP 1900 (Diesel) - Row 1903
                LocomotiveModel cp1900 = new DieselLocomotiveModel(
                                19.084, 3.062, 4.31,
                                "Sorefame - Alsthom", "CP 1900",
                                117, // Weight
                                100, // Max Speed
                                2, // Num Bogies
                                "Co-Co",
                                gauges,
                                42.5, // Operational Speed
                                396, // Traction
                                1623, // Power
                                4882 // Fuel Capacity (l)
                );

                // Modelo 3: Stadler E4000 (Diesel) - Rows 5034, 5036, 335...
                // ESTE MODELO ESTAVA EM FALTA NO TEU BOOTSTRAP ORIGINAL
                LocomotiveModel stadlerE4000 = new DieselLocomotiveModel(
                                23.02, 3.0, 4.264,
                                "Stadler", "E4000",
                                124, // Weight
                                120, // Max Speed
                                3, // Num Bogies (Co-Co geralmente implica 2 bogies de 3 eixos, mas CSV diz Num
                                   // Bogies: 3)
                                "Co-Co",
                                gauges,
                                100, // Operational Speed
                                400, // Traction
                                3178, // Power
                                6700 // Fuel Capacity
                );

                modelRepo.addModel(euroSprinter);
                modelRepo.addModel(cp1900);
                modelRepo.addModel(stadlerE4000);
        }
}
