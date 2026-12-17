package databaseMngt;

import DTO.LocomotivesDTO;
import DTO.WagonDTO;
import Mapper.FacilityMapper;
import Mapper.LocomotiveModelMapper;
import Mapper.TrainMapper;
import model.RailwaySystem.Facility.Facility;
import model.RailwaySystem.Line;
import model.RailwaySystem.Segment;
import model.RailwaySystem.Siding;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;
import model.RollingStock.Train;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.Date;

public final class QueryExecutor {

    private static QueryExecutor instance;
    private static Connection connection;

    private static final String SQL_GET_ALL_TRAIN_IDS = "SELECT trainID, maxLength FROM Train";

    private static final String SQL_GET_TRAIN_LOCOMOTIVES = """
            SELECT
                t.trainID,
                loc.plateNumber,
                loc.name AS instance_name,
                rs.service,
                rs.trainOperatorVat,
                rsm.model AS model_name,
                mk.name AS maker_name,
                rsm.weight,
                rsm.maxSpeed,
                dim.length,
                dim.width,
                dim.height,
                bog.bogiesNum,
                bog.bogiesConfiguration,
                lm.power AS loc_power,
                lm.traction AS loc_traction,
                lm.operationalSpeed AS loc_op_speed,
                elm.voltage,
                elm.frequency,
                dlm.fuelCapacity
            FROM Train t
            JOIN TrainLocomotive tl ON t.trainID = tl.trainID
            JOIN Locomotive loc ON tl.plateNumber = loc.plateNumber
            JOIN RollingStock rs ON loc.plateNumber = rs.plateNumber
            JOIN RollingStockModel rsm ON rs.modelID = rsm.modelID
            JOIN Maker mk ON rsm.makerID = mk.makerID
            JOIN Dimension dim ON rsm.dimensionID = dim.dimensionID
            JOIN Bogies bog ON rsm.bogiesID = bog.bogiesID
            JOIN LocomotiveModel lm ON rsm.modelID = lm.modelID
            LEFT JOIN ElectricLocomotiveModel elm ON lm.modelID = elm.modelID
            LEFT JOIN DieselLocomotiveModel dlm ON lm.modelID = dlm.modelID
            """;

    private static final String SQL_GET_TRAIN_WAGONS = """
            SELECT
                t.trainID,
                f.freightID,
                f.origin,
                f.destination,
                f.freightType,
                f.creationDate,
                w.plateNumber,
                rs.service,
                rs.trainOperatorVat,
                rsm.model AS model_name,
                mk.name AS maker_name,
                rsm.weight,
                rsm.maxSpeed,
                dim.length,
                dim.width,
                dim.height,
                bog.bogiesNum,
                bog.bogiesConfiguration,
                wm.payload AS wag_payload,
                wm.volume AS wag_volume,
                wm.tare AS wag_tare,
                wt.name AS wag_type_name
            FROM Train t
            JOIN TrainFreight tf ON t.trainID = tf.trainID
            JOIN Freight f ON tf.freightID = f.freightID
            JOIN WagonFreight wf ON f.freightID = wf.freightID
            JOIN Wagon w ON wf.plateNumber = w.plateNumber
            JOIN RollingStock rs ON w.plateNumber = rs.plateNumber
            JOIN RollingStockModel rsm ON rs.modelID = rsm.modelID
            JOIN Maker mk ON rsm.makerID = mk.makerID
            JOIN Dimension dim ON rsm.dimensionID = dim.dimensionID
            JOIN Bogies bog ON rsm.bogiesID = bog.bogiesID
            JOIN WagonModel wm ON rsm.modelID = wm.modelID
            JOIN WagonType wt ON wm.wagonTypeID = wt.wagonTypeID
            """;

    private static final String GET_FACILITIES_SCRIPT = "src/main/java/databaseMngt/scripts/get_facilities.sql";
    private static final String GET_WAGONS_BY_GOOD_TYPE_SCRIPT = "src/main/java/databaseMngt/scripts/get_wagons_by_good_type.sql";
    private static final String GET_AVAILABLE_LOCOMOTIVES_SCRIPT = "src/main/java/databaseMngt/scripts/get_available_locomotives.sql";

    private static final String FUNCTION_GET_LOCOMOTIVE_MODELS = "get_all_locomotives";

    private QueryExecutor() {
        try {
            ensureConnection();
            System.out.println("Connected to Database successfully!");
        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void ensureConnection() throws SQLException, IOException {
        if (connection == null || connection.isClosed()) {
            connection = DatabaseConnection.getConnection();
        }
    }

    public static QueryExecutor getInstance() {

        if (instance == null) {
            instance = new QueryExecutor();
        }

        return instance;
    }

    public List<Train> queryGetTrains() {
        List<Integer> trainIds = new ArrayList<>();
        Map<Integer, Double> trainLengths = new HashMap<>(); // Store maxLengths
        List<Map<String, Object>> rawLocos;
        List<Map<String, Object>> rawWagons;

        try {
            ensureConnection();

            // 1. Get All Train IDs and MaxLength
            try (Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery(SQL_GET_ALL_TRAIN_IDS)) {
                while (rs.next()) {
                    int id = rs.getInt("trainID");
                    double len = rs.getDouble("maxLength");
                    trainIds.add(id);
                    trainLengths.put(id, len);
                }
            }

            // 2. Get All Locomotives
            rawLocos = SQLFileExecutor.executeQuery(connection, SQL_GET_TRAIN_LOCOMOTIVES);

            // 3. Get All Wagons
            rawWagons = SQLFileExecutor.executeQuery(connection, SQL_GET_TRAIN_WAGONS);

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        // Map and Assemble
        var locosMap = TrainMapper.mapLocomotives(rawLocos);
        var wagonsMap = TrainMapper.mapWagons(rawWagons);

        return TrainMapper.assembleTrains(trainIds, locosMap, wagonsMap, trainLengths);
    }

    public HashMap<Integer, Facility> queryGetFacilities() {
        List<Map<String, Object>> rawFacilities;

        try {
            ensureConnection();
            rawFacilities = SQLFileExecutor.executeScript(connection, GET_FACILITIES_SCRIPT);
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return FacilityMapper.rowsToFacility(rawFacilities);
    }

    public HashMap<Integer, Facility> getConnectedFacilities(int facilityId) {
        String sql = """
                    SELECT DISTINCT
                         f.facilityID,
                         f.name
                     FROM Line l
                     JOIN Facility f
                         ON (
                             (l.startFacilityID = ? AND f.facilityID = l.endFacilityID)
                          OR (l.endFacilityID   = ? AND f.facilityID = l.startFacilityID)
                         )
                """;

        List<Map<String, Object>> rawFacilities = new ArrayList<>();

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                // Set both placeholders to the same facilityId
                stmt.setInt(1, facilityId);
                stmt.setInt(2, facilityId);

                try (ResultSet rs = stmt.executeQuery()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int cols = meta.getColumnCount();

                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();

                        for (int i = 1; i <= cols; i++) {
                            row.put(meta.getColumnLabel(i), rs.getObject(i));
                        }

                        rawFacilities.add(row);
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return FacilityMapper.rowsToFacility(rawFacilities);
    }

    public Line getLineBetween(String startFacilityName, String endFacilityName) throws SQLException {

        try {
            ensureConnection();
            String startFacilityId = getFacilityIdByName(startFacilityName);
            String endFacilityId = getFacilityIdByName(endFacilityName);

            String sql = """
                       SELECT
                            l.lineID,
                            l.name,
                            l.ownerVat,
                            g.gauge
                        FROM Line l
                        JOIN Gauge g ON g.gaugeID = l.gaugeID
                        WHERE
                            (l.startFacilityID = ? AND l.endFacilityID = ?)
                         OR (l.startFacilityID = ? AND l.endFacilityID = ?)
                    """;

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                // set parameters for both directions: (start = A AND end = B) OR (start = B AND
                // end = A)
                stmt.setString(1, startFacilityId);
                stmt.setString(2, endFacilityId);
                stmt.setString(3, endFacilityId);
                stmt.setString(4, startFacilityId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {

                        int id = rs.getInt("LINEID");
                        String name = rs.getString("NAME");
                        String ownerVat = rs.getString("OWNERVAT");
                        double gauge = rs.getDouble("GAUGE");

                        List<Segment> segments = getSegmentsByLineId(id);

                        return new Line(name, ownerVat, gauge, segments, id);
                    }
                }

            } catch (SQLException e) {
                System.err.println("Erro ao buscar linha entre facilities: " + e.getMessage());
                throw e;
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public List<Segment> getSegmentsByLineId(int lineId) throws SQLException {
        List<Segment> segments = new LinkedList<>();

        String sql = """
                    SELECT
                        s.segmentID AS SEGMENTID,
                        s.length AS LENGTH,
                        s.numTracks AS NUMTRACKS,
                        s.maxWeight AS MAXWEIGHT,
                        s.isElectric AS ISELECTRIC,
                        NVL(MAX(si.sidingLength), 0) AS SIDINGLENGTH,
                        NVL(MAX(si.sidingPosition), 0) AS SIDINGPOSITION,
                        NVL(MAX(si.sidingID), 0) AS SIDINGID
                    FROM Segment s
                    LEFT JOIN Siding si ON si.segmentID = s.segmentID
                    WHERE s.lineID = ?
                    GROUP BY s.segmentID, s.length, s.numTracks, s.maxWeight, s.isElectric, s.segmentOrder
                    ORDER BY s.segmentOrder ASC
                """;

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, lineId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        int segmentId = rs.getInt("SEGMENTID");
                        double length = rs.getDouble("LENGTH");
                        int numTracks = rs.getInt("NUMTRACKS");
                        double maxWeight = rs.getDouble("MAXWEIGHT");
                        boolean isElectric = rs.getBoolean("ISELECTRIC");

                        double sidingLen = rs.getDouble("SIDINGLENGTH");
                        double sidingPos = rs.getDouble("SIDINGPOSITION");
                        int sidingId = rs.getInt("SIDINGID"); // Retrieve Siding ID

                        boolean hasSiding = sidingLen > 0;

                        if (hasSiding) {
                            // Pass SegmentID and SidingID
                            Siding siding = new Siding(sidingId, sidingPos, sidingLen);
                            segments.add(new Segment(segmentId, length, numTracks, maxWeight, isElectric, siding));
                        } else {
                            segments.add(new Segment(segmentId, length, numTracks, maxWeight, isElectric));
                        }
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return segments;
    }

    public String getFacilityIdByName(String facilityName) throws SQLException {
        String facilityId = null;
        String sql = "SELECT facilityID FROM Facility WHERE name = ?";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, facilityName);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        facilityId = rs.getString("facilityID");
                    } else {
                        throw new SQLException("Facility não encontrada com o nome: " + facilityName);
                    }
                }
            }
        } catch (IOException e) {
            throw new SQLException("Failed ensuring connection", e);
        }
        return facilityId;
    }

    public List<LocomotiveModel> getLocomotiveModels() {

        List<Map<String, Object>> rawModels;
        try {
            ensureConnection();
            rawModels = SQLFileExecutor.executeFunction(connection, FUNCTION_GET_LOCOMOTIVE_MODELS);
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return LocomotiveModelMapper.fromRawData(rawModels);
    }

    public List<DTO.FreightDTO> getPendingFreights() {
        List<DTO.FreightDTO> freights = new ArrayList<>();
        String sql = "{ ? = call get_freights_no_train }";

        try {
            ensureConnection();
            try (CallableStatement stmt = connection.prepareCall(sql)) {
                stmt.registerOutParameter(1, -10); // OracleTypes.CURSOR
                stmt.execute();

                try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                    while (rs.next()) {
                        freights.add(new DTO.FreightDTO(
                                rs.getInt("freightID"),
                                rs.getInt("origin"),
                                rs.getInt("destination"),
                                rs.getDate("creationDate"),
                                rs.getInt("freightType")));
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return freights;
    }

    public int createFreight(int freightID, int originId, int destinationId, int freightType,
            java.util.Date creationDate) {
        String sql = "BEGIN create_freight_simple(?, ?, ?, ?, ?); END;";

        try {
            ensureConnection();
            try (CallableStatement stmt = connection.prepareCall(sql)) {
                stmt.setInt(1, freightID);
                stmt.setInt(2, originId);
                stmt.setInt(3, destinationId);
                stmt.setInt(4, freightType);
                stmt.setDate(5, new java.sql.Date(creationDate.getTime())); // converte java.util.Date para
                                                                            // java.sql.Date

                stmt.execute();
                return freightID;
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<graph.Station> getAllStations() {
        List<graph.Station> stations = new ArrayList<>();
        String sql = "{ ? = call get_all_stations }";

        try {
            ensureConnection();
            try (CallableStatement stmt = connection.prepareCall(sql)) {
                stmt.registerOutParameter(1, -10); // OracleTypes.CURSOR
                stmt.execute();

                try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                    while (rs.next()) {
                        int id = rs.getInt("facilityID");
                        String name = rs.getString("name");
                        stations.add(new graph.Station(id, name, 0.0, 0.0, 0.0, 0.0));
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return stations;
    }

    public graph.Station getStationById(int facilityId) {
        String sql = "SELECT f.facilityID, f.name " +
                "FROM Facility f JOIN Station s ON s.facilityID = f.facilityID " +
                "WHERE f.facilityID = ?";
        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, facilityId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int id = rs.getInt("facilityID");
                        String name = rs.getString("name");
                        return new graph.Station(id, name, 0.0, 0.0, 0.0, 0.0);
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<DTO.LineConnectionDTO> getAllSegments() {
        List<DTO.LineConnectionDTO> segments = new ArrayList<>();
        String sql = "{ ? = call get_all_line_connections }";

        try {
            ensureConnection();
            try (CallableStatement stmt = connection.prepareCall(sql)) {
                stmt.registerOutParameter(1, -10); // OracleTypes.CURSOR
                stmt.execute();

                try (ResultSet rs = (ResultSet) stmt.getObject(1)) {
                    while (rs.next()) {
                        segments.add(new DTO.LineConnectionDTO(
                                rs.getInt("startFacilityID"),
                                rs.getInt("endFacilityID"),
                                rs.getDouble("total_distance")));
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return segments;
    }

    public Map<String, Integer> getCargoes() {
        Map<String, Integer> cargoes = new LinkedHashMap<>();
        String sql = "SELECT goodTypeID, type FROM GoodType";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                    ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String type = rs.getString("type");
                    int id = rs.getInt("goodTypeID");
                    cargoes.put(type, id);
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }

        return cargoes;
    }

    public Map<String, Integer> getFreightTypes() {
        Map<String, Integer> cargoes = new LinkedHashMap<>();
        String sql = "SELECT wagonTypeID, name FROM WagonType";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                    ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String type = rs.getString("name");
                    int id = rs.getInt("wagonTypeID");
                    cargoes.put(type, id);
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }

        return cargoes;
    }

    public Map<String, Integer> getAllowedCargoes(int freightTypeID) {
        Map<String, Integer> cargoes = new LinkedHashMap<>();

        String sql = "SELECT gt.goodTypeID, gt.type " +
                "FROM GoodType gt " +
                "INNER JOIN AllowedCargo ac ON gt.goodTypeID = ac.goodTypeID " +
                "WHERE ac.wagonTypeID = ?";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setInt(1, freightTypeID);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String type = rs.getString("type");
                        int id = rs.getInt("goodTypeID");
                        cargoes.put(type, id);
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }

        return cargoes;
    }

    public List<WagonDTO> getAvailableWagonsByGoodType(int goodType) {

        List<WagonDTO> wagons = new ArrayList<>();

        try {
            ensureConnection();

            List<Map<String, Object>> rows = SQLFileExecutor.executeScript(connection, GET_WAGONS_BY_GOOD_TYPE_SCRIPT);

            for (Map<String, Object> row : rows) {

                int goodTypeId = ((Number) row.get("GOODTYPEID")).intValue();

                if (goodTypeId != goodType) {
                    continue;
                }

                wagons.add(new WagonDTO(
                        (String) row.get("PLATENUMBER"),
                        ((Number) row.get("MODELID")).intValue(),
                        (String) row.get("MODELNAME"),
                        goodTypeId,
                        ((Number) row.get("PAYLOADCAPACITY")).doubleValue(),
                        ((Number) row.get("HOMEFACILITYID")).intValue(),
                        ((Number) row.get("WEIGHT")).doubleValue(),
                        ((Number) row.get("LENGTH")).doubleValue(),
                        ((Number) row.get("ISASSIGNED")).intValue() == 1));
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return wagons;
    }

    public List<LocomotivesDTO> getAllAvailableLocomotives() {

        List<LocomotivesDTO> locomotives = new ArrayList<>();

        try {
            ensureConnection();

            List<Map<String, Object>> rows = SQLFileExecutor.executeScript(connection,
                    GET_AVAILABLE_LOCOMOTIVES_SCRIPT);

            for (Map<String, Object> row : rows) {

                locomotives.add(new LocomotivesDTO(
                        row.get("LOCOMOTIVENAME") != null ? (String) row.get("LOCOMOTIVENAME") : "",
                        (String) row.get("PLATENUMBER"),
                        ((Number) row.get("TRACTIONPOWER")).doubleValue(),
                        ((Number) row.get("POWER")).doubleValue(),
                        (String) row.get("MODELNAME"),
                        ((Number) row.get("LENGTH")).doubleValue(),
                        ((Number) row.get("ISASSIGNED")).intValue() == 1));
            }

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

        return locomotives;
    }

    public void assignLocomotiveToTrain(String plateNumber, int trainID) {
        String sql = "INSERT INTO TrainLocomotive (trainID, plateNumber) VALUES (?, ?)";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, trainID);
                stmt.setString(2, plateNumber);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to assign locomotive " + plateNumber + " to train " + trainID, e);
        }
    }

    public void assignWagonToFreight(String plateNumber, int freightID) {
        String sql = "INSERT INTO WagonFreight (freightID, plateNumber) VALUES (?, ?)";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, freightID);
                stmt.setString(2, plateNumber);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to assign wagon " + plateNumber + " to freight " + freightID, e);
        }
    }

    public void assignTrainToFreight(int freightID, int trainID) {
        String sql = "INSERT INTO TrainFreight (freightID, trainID) VALUES (?, ?)";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, freightID);
                stmt.setInt(2, trainID);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to assign train " + trainID + " to freight " + freightID, e);
        }
    }

    // --- SCHEDULER PERSISTENCE ---

    public void savePath(int trainId, int lineId, int seqOrder, java.sql.Timestamp arrival,
            java.sql.Timestamp departure) {
        String sql = "INSERT INTO Path (trainID, lineID, sequenceOrder, arrivalTime, departureTime) VALUES (?, ?, ?, ?, ?)";
        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, trainId);
                stmt.setInt(2, lineId);
                stmt.setInt(3, seqOrder);
                stmt.setTimestamp(4, arrival);
                stmt.setTimestamp(5, departure);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void savePathDeparture(int trainId, int facilityId, java.sql.Timestamp departureTime) {
        String sql = "INSERT INTO PathDeparture (trainID, facilityID, departureTime) VALUES (?, ?, ?)";
        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, trainId);
                stmt.setInt(2, facilityId);
                stmt.setTimestamp(3, departureTime);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<DTO.PathSegmentDTO> loadExistingSchedules() {
        List<DTO.PathSegmentDTO> paths = new ArrayList<>();
        // Query global schedule: Node-based
        // Path table has arrivalTime. PathDeparture has departureTime (joined by
        // pathID).
        String sql = """
                     SELECT p.trainID, p.pathOrder, p.facilityID, p.arrivalTime, pd.departureTime
                    FROM Path p
                    LEFT JOIN PathDeparture pd ON p.pathID = pd.pathID
                    WHERE p.isPlanned = '0'
                    ORDER BY p.trainID, p.pathOrder
                """;

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {

                        paths.add(new DTO.PathSegmentDTO(
                                rs.getInt("trainID"),
                                rs.getInt("facilityID"), // Storing FacilityID here!
                                rs.getTimestamp("arrivalTime").toLocalDateTime(),
                                rs.getTimestamp("departureTime") != null
                                        ? rs.getTimestamp("departureTime").toLocalDateTime()
                                        : rs.getTimestamp("arrivalTime").toLocalDateTime()));
                    }
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return paths;
    }

    public boolean isTrainScheduled(int trainID) {
        String sql = "SELECT 1 FROM Path WHERE trainID = ?";
        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, trainID);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Line getLineById(int lineId) throws SQLException {
        String sql = "SELECT name, ownerVat, gauge FROM Line JOIN Gauge ON Line.gaugeID = Gauge.gaugeID WHERE lineID = ?";
        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, lineId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String name = rs.getString("name");
                        String owner = rs.getString("ownerVat");
                        double gauge = rs.getDouble("gauge");
                        List<Segment> segments = getSegmentsByLineId(lineId);
                        return new Line(name, owner, gauge, segments, lineId);
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void saveScheduleEvent(int trainID, int order, int facilityID, java.sql.Timestamp arrival,
            java.sql.Timestamp departure) {
        String getIdSql = "SELECT NVL(MAX(pathID), 0) + 1 FROM Path";
        String insertPathSql = "INSERT INTO Path (pathID, pathOrder, trainID, isPlanned, facilityID, arrivalTime) VALUES (?, ?, ?, '0', ?, ?)";
        String insertDepSql = "INSERT INTO PathDeparture (pathID, departureTime) VALUES (?, ?)";

        try {
            ensureConnection();
            try (Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery(getIdSql)) {

                int pathId = 0;
                if (rs.next()) {
                    pathId = rs.getInt(1);
                }

                try (PreparedStatement startPath = connection.prepareStatement(insertPathSql)) {
                    startPath.setInt(1, pathId);
                    startPath.setInt(2, order);
                    startPath.setInt(3, trainID);
                    startPath.setInt(4, facilityID);
                    startPath.setTimestamp(5, arrival);
                    startPath.executeUpdate();
                }

                try (PreparedStatement endPath = connection.prepareStatement(insertDepSql)) {
                    endPath.setInt(1, pathId);
                    endPath.setTimestamp(2, departure);
                    endPath.executeUpdate();
                }
            } catch (SQLException e) {
                System.err.println("Error saving schedule event: " + e.getMessage());
                throw e;
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void registerTrain(int trainID, Date date, double maxLength, String operatorID) {
        String sql = "INSERT INTO Train (trainID, SCHEDULEDSTART, maxLength, OPERATORVAT) VALUES (?, ?, ?, ?)";

        try {
            ensureConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, trainID);
                stmt.setDate(2, new java.sql.Date(date.getTime()));
                stmt.setDouble(3, maxLength);
                stmt.setString(4, operatorID);
                stmt.executeUpdate();
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }

    }
}
