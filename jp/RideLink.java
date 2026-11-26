import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.List;

// ============================================================================
// MODULE 1: EXCEPTION GUARD MODULE (Custom Exception Hierarchy)
// ============================================================================

class RideLinkException extends Exception {
    public RideLinkException(String message) { super(message); }
}

class NoDriverAvailableException extends RideLinkException {
    public NoDriverAvailableException(String message) { super(message); }
}

class InvalidLocationException extends RideLinkException {
    public InvalidLocationException(String message) { super(message); }
}

class CancellationPenaltyException extends RideLinkException {
    public CancellationPenaltyException(String message) { super(message); }
}


// ============================================================================
// MODULE 2: INTERFACES & OOP HIERARCHY (Inheritance & Polymorphism)
// ============================================================================

interface Rateable {
    void rate(int stars);
    double averageRating();
    void feedback(String text);
}

abstract class Ride {
    public static final double PLATFORM_FEE = 10.0; // final constant
    protected String rideId;
    protected String pickup;
    protected String drop;
    protected double distanceKm;

    public Ride(String rideId, String pickup, String drop, double distanceKm) {
        this.rideId = rideId;
        this.pickup = pickup;
        this.drop = drop;
        this.distanceKm = distanceKm;
    }

    // final method - cannot be overridden
    public final String rideCode() { return "RL-" + rideId.toUpperCase(); }

    // abstract method - runtime polymorphism / dynamic method dispatch
    public abstract double fare(double surge);

    public String getRideId()     { return rideId; }
    public String getPickup()     { return pickup; }
    public String getDrop()       { return drop; }
    public double getDistanceKm() { return distanceKm; }

    @Override
    public String toString() {
        return "Ride[" + rideCode() + " | " + pickup + " -> " + drop + " | " + distanceKm + " km]";
    }
}

class AutoRide extends Ride {
    private static final double BASE = 30.0, PER_KM = 12.0;
    public AutoRide(String id, String p, String d, double dist) { super(id, p, d, dist); }
    @Override public double fare(double surge) { return (BASE + distanceKm * PER_KM) * surge + PLATFORM_FEE; }
}

class BikeRide extends Ride {
    private static final double BASE = 20.0, PER_KM = 8.0;
    public BikeRide(String id, String p, String d, double dist) { super(id, p, d, dist); }
    @Override public double fare(double surge) { return (BASE + distanceKm * PER_KM) * surge + PLATFORM_FEE; }
}

class CarRide extends Ride {
    protected static final double BASE = 50.0, PER_KM = 15.0;
    protected double acCharge = 25.0;
    public CarRide(String id, String p, String d, double dist) { super(id, p, d, dist); }
    @Override public double fare(double surge) { return (BASE + distanceKm * PER_KM + acCharge) * surge + PLATFORM_FEE; }
}

// Multilevel Inheritance: Ride -> CarRide -> SedanRide (final class)
final class SedanRide extends CarRide {
    private final double LUXURY = 1.25;
    public SedanRide(String id, String p, String d, double dist) { super(id, p, d, dist); }
    @Override public double fare(double surge) { return super.fare(surge) * LUXURY; }
}


// ============================================================================
// MODULE 3: ENTITY CLASSES (Constructor Overloading, Object overrides)
// ============================================================================

class Driver implements Rateable {
    private String driverId, name, vehicleNo, category;
    private double x, y;
    private boolean available;
    private int totalStars = 20, ratingCount = 4;

    // Overloaded Constructor 1
    public Driver(String name) {
        this("D-" + (System.currentTimeMillis() % 9000 + 1000), name, "AP-00-0000", "Auto", 0, 0);
    }
    // Overloaded Constructor 2
    public Driver(String name, String vehicleNo) {
        this("D-" + (System.currentTimeMillis() % 9000 + 1000), name, vehicleNo, "Auto", 0, 0);
    }
    // Overloaded Constructor 3: Master constructor
    public Driver(String driverId, String name, String vehicleNo, String category, double x, double y) {
        this.driverId  = driverId;
        this.name      = name;
        this.vehicleNo = vehicleNo;
        this.category  = category;
        this.x = x;
        this.y = y;
        this.available = true;
    }

    public String  getDriverId()  { return driverId; }
    public String  getName()      { return name; }
    public String  getVehicleNo() { return vehicleNo; }
    public String  getCategory()  { return category; }
    public double  getX()         { return x; }
    public double  getY()         { return y; }
    public boolean isAvailable()  { return available; }
    public void    setAvailable(boolean a) { this.available = a; }
    public void    setLocation(double x, double y) { this.x = x; this.y = y; }

    @Override public void rate(int stars) {
        if (stars >= 1 && stars <= 5) { totalStars += stars; ratingCount++; }
    }
    @Override public double averageRating() {
        return ratingCount == 0 ? 0 : (double) totalStars / ratingCount;
    }
    @Override public void feedback(String t) {
        System.out.println("Feedback for " + name + ": " + t);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Driver)) return false;
        return Objects.equals(driverId, ((Driver) o).driverId);
    }
    @Override public int hashCode() { return Objects.hash(driverId); }
    @Override public String toString() { return String.format("%s [%s | %s]", name, driverId, category); }
}

class Rider {
    private String riderId, name, phone;
    public Rider(String riderId, String name, String phone) {
        this.riderId = riderId; this.name = name; this.phone = phone;
    }
    public String getRiderId() { return riderId; }
    public String getName()    { return name; }
    public String getPhone()   { return phone; }
    @Override public String toString() { return name + " [" + riderId + "]"; }
}

class RideRequest {
    private static int counter = 1000;
    private final int requestId;
    private final String riderId, pickup, drop, category;
    private final double pickupX, pickupY, dropX, dropY;

    public RideRequest(String riderId, String pickup, String drop, String category,
                       double px, double py, double dx, double dy) {
        this.requestId = ++counter;
        this.riderId = riderId; this.pickup = pickup; this.drop = drop; this.category = category;
        this.pickupX = px; this.pickupY = py; this.dropX = dx; this.dropY = dy;
    }

    public int    getRequestId() { return requestId; }
    public String getRiderId()   { return riderId; }
    public String getPickup()    { return pickup; }
    public String getDrop()      { return drop; }
    public String getCategory()  { return category; }
    public double getPickupX()   { return pickupX; }
    public double getPickupY()   { return pickupY; }
    public double getDropX()     { return dropX; }
    public double getDropY()     { return dropY; }

    public double calculateDistance() {
        double dx = dropX - pickupX, dy = dropY - pickupY;
        double d = Math.sqrt(dx * dx + dy * dy);
        return d == 0 ? 2.5 : Math.round(d * 10.0) / 10.0;
    }
}

class Trip implements Serializable {
    private static final long serialVersionUID = 1L;
    private int tripId, rating;
    private String riderId, driverId, status;
    private double distance, fare;

    public Trip(int tripId, String riderId, String driverId, double distance, double fare, int rating, String status) {
        this.tripId = tripId; this.riderId = riderId; this.driverId = driverId;
        this.distance = distance; this.fare = fare; this.rating = rating; this.status = status;
    }

    public int    getTripId()   { return tripId; }
    public String getRiderId()  { return riderId; }
    public String getDriverId() { return driverId; }
    public double getDistance() { return distance; }
    public double getFare()     { return fare; }
    public int    getRating()   { return rating; }
    public String getStatus()   { return status; }
    public void   setStatus(String s) { this.status = s; }
    public void   setRating(int r)    { this.rating = r; }

    @Override public String toString() {
        return String.format("Trip #%d | Rider: %s | Driver: %s | %.1f km | Rs. %.2f | %s",
                tripId, riderId, driverId, distance, fare, status);
    }
}


// ============================================================================
// MODULE 4: DATABASE MANAGER (SQLite JDBC, PreparedStatement, CRUD)
// ============================================================================

class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:rides.db";
    private Connection conn;

    public DatabaseManager() { initDB(); }

    public Connection getConn() throws SQLException {
        if (conn == null || conn.isClosed()) conn = DriverManager.getConnection(DB_URL);
        return conn;
    }

    private void initDB() {
        try (Connection c = getConn(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS riders (" +
                    "rider_id TEXT PRIMARY KEY, name TEXT, phone TEXT)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS drivers (" +
                    "driver_id TEXT PRIMARY KEY, name TEXT, vehicle_no TEXT, " +
                    "category TEXT, x REAL, y REAL, available INTEGER, rating REAL DEFAULT 5.0)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS trips (" +
                    "trip_id INTEGER PRIMARY KEY AUTOINCREMENT, rider_id TEXT, driver_id TEXT, " +
                    "distance REAL, fare REAL, rating INTEGER DEFAULT 5, status TEXT)");
            seedData(c);
        } catch (SQLException e) { System.err.println("DB Init Error: " + e.getMessage()); }
    }

    private void seedData(Connection c) throws SQLException {
        // Seed 20 Riders
        try (Statement cs = c.createStatement(); ResultSet rs = cs.executeQuery("SELECT COUNT(*) FROM riders")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String[] names = {"Tejaswi","Aarav","Pooja","Vikram","Sneha","Rahul","Ananya","Rohan",
                                  "Divya","Suresh","Kavya","Manish","Meera","Karthik","Swati","Naveen",
                                  "Deepa","Arjun","Bhavana","Sanjay"};
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO riders VALUES(?,?,?)")) {
                    for (int i = 0; i < names.length; i++) {
                        ps.setString(1, "R" + (101 + i));
                        ps.setString(2, names[i]);
                        ps.setString(3, "9876543" + (200 + i));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
        // Seed 20 Drivers
        try (Statement cs = c.createStatement(); ResultSet rs = cs.executeQuery("SELECT COUNT(*) FROM drivers")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String[] dnames = {"Prakash","Ramesh","Ganesh","Mahesh","Rajesh","Suresh","Naresh","Dinesh",
                                   "Venkat","Krishna","Murthy","Ravi","Mohan","Harish","Somu","Chanti",
                                   "Srinu","Govind","Balaji","Anil"};
                String[] cats = {"Auto","Bike","Car","Sedan"};
                Random rand = new Random(42);
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO drivers VALUES(?,?,?,?,?,?,?,?)")) {
                    for (int i = 0; i < dnames.length; i++) {
                        ps.setString(1, "D" + (i + 1));
                        ps.setString(2, dnames[i]);
                        ps.setString(3, "AP-16-" + (1000 + i));
                        ps.setString(4, cats[i % cats.length]);
                        ps.setDouble(5, 15 + rand.nextInt(70));
                        ps.setDouble(6, 15 + rand.nextInt(70));
                        ps.setInt(7, 1);
                        ps.setDouble(8, 4.0 + rand.nextDouble());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
        // Seed 20 Trips
        try (Statement cs = c.createStatement(); ResultSet rs = cs.executeQuery("SELECT COUNT(*) FROM trips")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO trips (rider_id,driver_id,distance,fare,rating,status) VALUES(?,?,?,?,?,?)")) {
                    for (int i = 1; i <= 20; i++) {
                        ps.setString(1, "R" + (100 + (i % 20) + 1));
                        ps.setString(2, "D" + (i % 20 + 1));
                        ps.setDouble(3, 3.5 + i * 0.8);
                        ps.setDouble(4, 50.0 + i * 18.5);
                        ps.setInt(5, 4 + (i % 2));
                        ps.setString(6, "COMPLETED");
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
    }

    public List<Driver> loadDrivers() {
        List<Driver> list = new ArrayList<>();
        try (Connection c = getConn(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM drivers")) {
            while (rs.next()) {
                Driver d = new Driver(rs.getString("driver_id"), rs.getString("name"),
                        rs.getString("vehicle_no"), rs.getString("category"),
                        rs.getDouble("x"), rs.getDouble("y"));
                d.setAvailable(rs.getInt("available") == 1);
                list.add(d);
            }
        } catch (SQLException e) { System.err.println("Load drivers error: " + e.getMessage()); }
        return list;
    }

    public int saveTrip(String riderId, String driverId, double dist, double fare, String status) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO trips(rider_id,driver_id,distance,fare,status) VALUES(?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, riderId); ps.setString(2, driverId);
            ps.setDouble(3, dist);    ps.setDouble(4, fare);
            ps.setString(5, status);  ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { System.err.println("Save trip error: " + e.getMessage()); }
        return -1;
    }

    public void updateTripStatus(int tripId, String status) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement("UPDATE trips SET status=? WHERE trip_id=?")) {
            ps.setString(1, status); ps.setInt(2, tripId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("Update trip error: " + e.getMessage()); }
    }

    public void updateDriverStatus(String driverId, boolean available) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement("UPDATE drivers SET available=? WHERE driver_id=?")) {
            ps.setInt(1, available ? 1 : 0); ps.setString(2, driverId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("Update driver error: " + e.getMessage()); }
    }

    public void resetAllDriversToAvailable() {
        try (Connection c = getConn(); Statement s = c.createStatement()) {
            s.executeUpdate("UPDATE drivers SET available = 1");
        } catch (SQLException e) { System.err.println("Reset drivers error: " + e.getMessage()); }
    }

    public List<Trip> loadAllTrips() {
        List<Trip> list = new ArrayList<>();
        try (Connection c = getConn(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM trips")) {
            while (rs.next())
                list.add(new Trip(rs.getInt("trip_id"), rs.getString("rider_id"),
                        rs.getString("driver_id"), rs.getDouble("distance"), rs.getDouble("fare"),
                        rs.getInt("rating"), rs.getString("status")));
        } catch (SQLException e) { System.err.println("Load trips error: " + e.getMessage()); }
        return list;
    }

    public void syncTripsFromList(List<Trip> restoredTrips) {
        try (Connection c = getConn()) {
            for (Trip t : restoredTrips) {
                String checkSql = "SELECT COUNT(*) FROM trips WHERE trip_id = ?";
                try (PreparedStatement check = c.prepareStatement(checkSql)) {
                    check.setInt(1, t.getTripId());
                    ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) == 0) {
                        String ins = "INSERT INTO trips (trip_id, rider_id, driver_id, distance, fare, rating, status) VALUES (?,?,?,?,?,?,?)";
                        try (PreparedStatement ips = c.prepareStatement(ins)) {
                            ips.setInt(1, t.getTripId());
                            ips.setString(2, t.getRiderId());
                            ips.setString(3, t.getDriverId());
                            ips.setDouble(4, t.getDistance());
                            ips.setDouble(5, t.getFare());
                            ips.setInt(6, t.getRating());
                            ips.setString(7, t.getStatus());
                            ips.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Sync error: " + e.getMessage());
        }
    }
}


// ============================================================================
// MODULE 5: DISPATCH SERVICE (7 Collections + Iterator + Synchronization)
// ============================================================================

class DispatchService {
    // 1. ArrayList  - ordered indexed list of all drivers
    private final List<Driver>             drivers;
    // 2. LinkedList - FIFO queue of pending ride requests
    private final LinkedList<RideRequest>  pendingRequests = new LinkedList<>();
    // 3. HashSet    - O(1) lookup for busy driver IDs
    private final HashSet<String>          busyDrivers     = new HashSet<>();
    // 4. TreeSet    - auto-sorted candidate distances (ascending)
    private final TreeSet<Double>          distances       = new TreeSet<>();
    // 5. HashMap    - maps tripId -> active Ride object
    private final HashMap<Integer, Ride>   activeRides     = new HashMap<>();
    // 6. Hashtable  - thread-safe per-km rate lookup by category
    private final Hashtable<String,Double> rates           = new Hashtable<>();
    // 7. Vector     - thread-safe activity log list
    private final Vector<String>           rideLogs        = new Vector<>();

    // Map to track all currently ongoing active trips
    private final Map<Integer, Trip> activeTripsMap = Collections.synchronizedMap(new LinkedHashMap<>());

    // Demand per hour array: int[24] as required by syllabus
    private final int[] hourlyDemand = new int[24];

    private final DatabaseManager dbManager;
    private final Object          driverLock = new Object();
    private volatile double       currentSurge = 1.0;

    public DispatchService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.drivers   = new ArrayList<>(dbManager.loadDrivers());
        rates.put("AUTO", 12.0);
        rates.put("BIKE", 8.0);
        rates.put("CAR", 15.0);
        rates.put("SEDAN", 18.0);

        Random r = new Random(101);
        for (int i = 0; i < 24; i++) {
            if (i >= 8 && i <= 10) hourlyDemand[i] = 18 + r.nextInt(15);
            else if (i >= 17 && i <= 20) hourlyDemand[i] = 22 + r.nextInt(18);
            else if (i >= 0 && i <= 5) hourlyDemand[i] = 2 + r.nextInt(5);
            else hourlyDemand[i] = 8 + r.nextInt(10);
        }
    }

    public synchronized void   setSurge(double s) { currentSurge = s; }
    public synchronized double getSurge()          { return currentSurge; }
    public List<Driver>   getDrivers()             { return drivers; }
    public Vector<String> getRideLogs()            { return rideLogs; }
    public int[]          getHourlyDemand()        { return hourlyDemand; }

    public Map<Integer, Trip> getActiveTripsMap() {
        return activeTripsMap;
    }

    public void log(String msg) {
        rideLogs.add(msg);
        System.out.println("[LOG] " + msg);
    }

    public void resetAllDrivers() {
        synchronized (driverLock) {
            busyDrivers.clear();
            activeTripsMap.clear();
            for (Driver d : drivers) {
                d.setAvailable(true);
            }
            dbManager.resetAllDriversToAvailable();
            log("FLEET RESET: All drivers are now FREE (Green).");
            driverLock.notifyAll();
        }
    }

    // Method Overloading - Variant 1 (minimal parameters)
    public Trip requestRide(String riderId, String pickup, String drop) throws RideLinkException {
        return requestRide(riderId, pickup, drop, "Auto");
    }
    // Method Overloading - Variant 2 (with category)
    public Trip requestRide(String riderId, String pickup, String drop, String cat) throws RideLinkException {
        Random r = new Random();
        return requestRide(riderId, pickup, drop, cat,
                15 + r.nextInt(60), 15 + r.nextInt(60), 20 + r.nextInt(60), 20 + r.nextInt(60));
    }
    // Method Overloading - Variant 3 (full parameters with coordinates)
    public Trip requestRide(String riderId, String pickup, String drop, String cat,
                            double x1, double y1, double x2, double y2) throws RideLinkException {

        if (pickup == null || drop == null || pickup.trim().equalsIgnoreCase(drop.trim()))
            throw new InvalidLocationException("Pickup and Drop cannot be the same location!");
        if (x1 < 0 || x1 > 100 || y1 < 0 || y1 > 100 || x2 < 0 || x2 > 100 || y2 < 0 || y2 > 100)
            throw new InvalidLocationException("Coordinates out of city boundary (0-100)!");

        RideRequest req = new RideRequest(riderId, pickup, drop, cat, x1, y1, x2, y2);
        pendingRequests.add(req);
        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourlyDemand[currentHour]++;
        log("Request #" + req.getRequestId() + " queued (" + cat + ")");

        Driver assigned;
        double dist = req.calculateDistance();

        // synchronized block prevents two riders from grabbing the same nearest driver
        synchronized (driverLock) {
            distances.clear();
            for (Driver d : drivers)
                if (d.isAvailable() && !busyDrivers.contains(d.getDriverId()) &&
                    d.getCategory().equalsIgnoreCase(cat))
                    distances.add(Math.sqrt(Math.pow(d.getX() - x1, 2) + Math.pow(d.getY() - y1, 2)));

            if (distances.isEmpty()) {
                throw new NoDriverAvailableException("All " + cat + " drivers are currently BUSY (Red)! Click 'Simulate All Ongoing Rides' or 'Reset Fleet'.");
            }

            double nearest = distances.first(); // TreeSet gives the smallest distance
            assigned = null;
            for (Driver d : drivers) {
                if (d.isAvailable() && !busyDrivers.contains(d.getDriverId()) &&
                    d.getCategory().equalsIgnoreCase(cat)) {
                    double dd = Math.sqrt(Math.pow(d.getX()-x1,2) + Math.pow(d.getY()-y1,2));
                    if (Math.abs(dd - nearest) < 0.001) { assigned = d; break; }
                }
            }
            if (assigned == null) throw new NoDriverAvailableException("Driver allocation failed.");

            assigned.setAvailable(false);
            busyDrivers.add(assigned.getDriverId());
            dbManager.updateDriverStatus(assigned.getDriverId(), false);
        }

        // Dynamic Method Dispatch - polymorphic Ride creation
        String rideId = "RD-" + (new Random().nextInt(90000) + 10000);
        Ride ride;
        switch (cat.toUpperCase()) {
            case "BIKE":  ride = new BikeRide(rideId, pickup, drop, dist);  break;
            case "CAR":   ride = new CarRide(rideId, pickup, drop, dist);   break;
            case "SEDAN": ride = new SedanRide(rideId, pickup, drop, dist); break;
            default:      ride = new AutoRide(rideId, pickup, drop, dist);  break;
        }

        double fare   = Math.round(ride.fare(currentSurge) * 100.0) / 100.0;
        int    tripId = dbManager.saveTrip(riderId, assigned.getDriverId(), dist, fare, "ASSIGNED");
        Trip   trip   = new Trip(tripId, riderId, assigned.getDriverId(), dist, fare, 5, "ASSIGNED");

        activeRides.put(tripId, ride);
        activeTripsMap.put(tripId, trip);

        log(String.format("MATCHED: Trip #%d | %s -> Driver %s (%s) | Rs. %.2f | Surge %.1fx",
                tripId, riderId, assigned.getName(), cat, fare, currentSurge));

        // Iterator: safely remove matched request from pending queue
        Iterator<RideRequest> it = pendingRequests.iterator();
        while (it.hasNext()) {
            if (it.next().getRequestId() == req.getRequestId()) { it.remove(); break; }
        }
        return trip;
    }

    public void releaseDriver(String driverId) {
        synchronized (driverLock) {
            for (Driver d : drivers) {
                if (d.getDriverId().equals(driverId)) {
                    d.setAvailable(true);
                    busyDrivers.remove(driverId);
                    dbManager.updateDriverStatus(driverId, true);
                    log("Driver " + d.getName() + " (" + driverId + ") is now FREE (Green).");
                    driverLock.notifyAll(); // inter-thread communication via wait/notify
                    break;
                }
            }
        }
    }

    public void cancelTrip(int tripId, boolean driverArrived, String driverId) throws CancellationPenaltyException {
        if (driverArrived) {
            throw new CancellationPenaltyException("Driver already arrived! Rs. 50 penalty applied.");
        }
        dbManager.updateTripStatus(tripId, "CANCELLED");
        activeTripsMap.remove(tripId);
        if (driverId != null) {
            releaseDriver(driverId);
        }
        log("Trip #" + tripId + " cancelled. Driver freed.");
    }
}


// ============================================================================
// MODULE 6: MULTITHREADING (Concurrent Ride Simulations)
// ============================================================================

class RideSimulationThread extends Thread {
    private final Trip trip;
    private final DispatchService svc;
    private final DatabaseManager db;

    public RideSimulationThread(Trip trip, DispatchService svc, DatabaseManager db) {
        super("SimThread-Trip#" + trip.getTripId());
        this.trip = trip; this.svc = svc; this.db = db;
    }

    @Override
    public void run() {
        try {
            svc.log(getName() + " started [Priority=" + getPriority() + "]");

            Thread.sleep(1200 + (new Random().nextInt(1000)));
            trip.setStatus("DRIVER_ARRIVED");
            db.updateTripStatus(trip.getTripId(), "DRIVER_ARRIVED");
            svc.log("Trip #" + trip.getTripId() + " -> Driver arrived at pickup point.");

            Thread.sleep(1800 + (new Random().nextInt(1200)));
            trip.setStatus("IN_TRANSIT");
            db.updateTripStatus(trip.getTripId(), "IN_TRANSIT");
            svc.log("Trip #" + trip.getTripId() + " -> Driving towards destination...");

            Thread.sleep(1800 + (new Random().nextInt(1200)));
            trip.setStatus("COMPLETED");
            db.updateTripStatus(trip.getTripId(), "COMPLETED");
            svc.log("Trip #" + trip.getTripId() + " -> COMPLETED! Passenger dropped off.");

            // Remove from active trips map
            svc.getActiveTripsMap().remove(trip.getTripId());

            // Driver is freed and turns back to Green!
            svc.releaseDriver(trip.getDriverId());
        } catch (InterruptedException e) {
            svc.log("Simulation interrupted: " + e.getMessage());
        }
    }
}

class SurgeCalculator implements Runnable {
    private final DispatchService svc;
    private volatile boolean running = true;

    public SurgeCalculator(DispatchService svc) { this.svc = svc; }
    public void stop() { running = false; }

    @Override
    public void run() {
        Thread.currentThread().setPriority(Thread.MIN_PRIORITY);
        while (running) {
            try {
                Thread.sleep(4000);
                long busy  = svc.getDrivers().stream().filter(d -> !d.isAvailable()).count();
                long total = svc.getDrivers().size();
                double ratio = total == 0 ? 0 : (double) busy / total;
                svc.setSurge(ratio > 0.6 ? 1.5 : ratio > 0.3 ? 1.2 : 1.0);
            } catch (InterruptedException e) { break; }
        }
    }
}


// ============================================================================
// MODULE 7: BYTE STREAM I/O (FileOutputStream, FileInputStream backup)
// ============================================================================

class BackupManager {
    private static final String FILE = "trips.dat";

    public static int backup(List<Trip> trips) {
        int count = 0;
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(FILE))) {
            dos.writeInt(trips.size());
            for (Trip t : trips) {
                dos.writeInt(t.getTripId());
                dos.writeUTF(t.getRiderId());
                dos.writeUTF(t.getDriverId());
                dos.writeDouble(t.getDistance());
                dos.writeDouble(t.getFare());
                dos.writeInt(t.getRating());
                dos.writeUTF(t.getStatus());
                count++;
            }
        } catch (IOException e) { System.err.println("Backup error: " + e.getMessage()); }
        return count;
    }

    public static List<Trip> restore() {
        List<Trip> list = new ArrayList<>();
        if (!new File(FILE).exists()) return list;
        try (DataInputStream dis = new DataInputStream(new FileInputStream(FILE))) {
            int n = dis.readInt();
            for (int i = 0; i < n; i++)
                list.add(new Trip(dis.readInt(), dis.readUTF(), dis.readUTF(),
                        dis.readDouble(), dis.readDouble(), dis.readInt(), dis.readUTF()));
        } catch (IOException e) { System.err.println("Restore error: " + e.getMessage()); }
        return list;
    }
}


// ============================================================================
// MODULE 8: CUSTOM GRAPHICS PANELS
// ============================================================================

class StatCardsCanvas extends Canvas {
    private final DispatchService svc;
    private final DatabaseManager db;

    public StatCardsCanvas(DispatchService svc, DatabaseManager db) {
        this.svc = svc;
        this.db = db;
        setBackground(new Color(11, 19, 43));
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(11, 19, 43));
        g2.fillRect(0, 0, w, h);

        List<Driver> drivers = svc.getDrivers();
        long availCount = drivers.stream().filter(Driver::isAvailable).count();
        long busyCount  = drivers.size() - availCount;
        List<Trip> trips = db.loadAllTrips();
        double totalRevenue = trips.stream().mapToDouble(Trip::getFare).sum();
        int ongoingCount = svc.getActiveTripsMap().size();

        String[][] cards = {
            {"ACTIVE FLEET", drivers.size() + " Units", availCount + " Free | " + busyCount + " Busy"},
            {"SURGE PRICING", String.format("%.1fx", svc.getSurge()), (svc.getSurge() > 1.0 ? "High Demand" : "Standard Rate")},
            {"ONGOING RIDES", ongoingCount + " In Progress", (ongoingCount > 0 ? "Click Simulate All" : "Ready for requests")},
            {"PLATFORM REVENUE", "Rs. " + (int) totalRevenue, trips.size() + " Total Trips"},
            {"DISPATCH HEALTH", "100%", "Threads & SQLite Online"}
        };

        int cardW = (w - 24) / 5;
        int cardH = h - 12;

        for (int i = 0; i < cards.length; i++) {
            int cx = 12 + i * cardW;
            int cy = 6;

            g2.setColor(new Color(28, 37, 65));
            g2.fillRoundRect(cx, cy, cardW - 8, cardH, 8, 8);

            Color accent;
            if (i == 0) accent = (busyCount > 0 ? new Color(247, 127, 0) : new Color(16, 185, 129));
            else if (i == 1) accent = (svc.getSurge() > 1.0 ? new Color(247, 127, 0) : new Color(72, 202, 228));
            else if (i == 2) accent = (ongoingCount > 0 ? new Color(239, 68, 68) : new Color(168, 85, 247));
            else if (i == 3) accent = new Color(16, 185, 129);
            else accent = new Color(56, 189, 248);

            g2.setColor(accent);
            g2.fillRoundRect(cx, cy, 4, cardH, 4, 4);

            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(new Color(148, 163, 184));
            g2.drawString(cards[i][0], cx + 12, cy + 18);

            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            g2.setColor(Color.WHITE);
            g2.drawString(cards[i][1], cx + 12, cy + 42);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(accent);
            g2.drawString(cards[i][2], cx + 12, cy + 58);
        }
    }
}

class DriverMapCanvas extends Canvas {
    private final DispatchService svc;
    private double selX = 50, selY = 50;

    public DriverMapCanvas(DispatchService svc) {
        this.svc = svc;
        setBackground(new Color(15, 23, 42));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                selX = Math.round(e.getX() / (double) getWidth()  * 100.0 * 10.0) / 10.0;
                selY = Math.round(e.getY() / (double) getHeight() * 100.0 * 10.0) / 10.0;
                repaint();
            }
        });
    }

    public double getSelX() { return selX; }
    public double getSelY() { return selY; }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(15, 23, 42));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(30, 41, 59));
        for (int i = 0; i <= w; i += 40) g2.drawLine(i, 0, i, h);
        for (int j = 0; j <= h; j += 40) g2.drawLine(0, j, w, j);

        g2.setColor(new Color(30, 58, 88));
        int cx = w / 2, cy = h / 2;
        int maxR = Math.min(w, h) / 2 - 10;
        g2.drawOval(cx - maxR, cy - maxR, maxR * 2, maxR * 2);
        g2.drawOval(cx - (maxR * 2 / 3), cy - (maxR * 2 / 3), (maxR * 4 / 3), (maxR * 4 / 3));
        g2.drawOval(cx - (maxR / 3), cy - (maxR / 3), (maxR * 2 / 3), (maxR * 2 / 3));

        // Draw Drivers
        for (Driver d : svc.getDrivers()) {
            int px = (int)(d.getX() / 100.0 * w);
            int py = (int)(d.getY() / 100.0 * h);

            if (d.isAvailable()) {
                g2.setColor(new Color(16, 185, 129, 60));
                g2.fillOval(px - 10, py - 10, 20, 20);
                g2.setColor(new Color(16, 185, 129));
                g2.fillOval(px - 5, py - 5, 10, 10);
            } else {
                g2.setColor(new Color(239, 68, 68, 80));
                g2.fillOval(px - 10, py - 10, 20, 20);
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval(px - 5, py - 5, 10, 10);
            }

            g2.setColor(new Color(226, 232, 240));
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.drawString(d.getDriverId(), px - 8, py - 11);
        }

        // Draw Selected Pickup Point
        int sx = (int)(selX / 100.0 * w);
        int sy = (int)(selY / 100.0 * h);

        g2.setColor(new Color(56, 189, 248, 60));
        g2.fillOval(sx - 18, sy - 18, 36, 36);
        g2.setColor(new Color(56, 189, 248, 120));
        g2.drawOval(sx - 12, sy - 12, 24, 24);
        g2.setColor(new Color(56, 189, 248));
        g2.fillOval(sx - 4, sy - 4, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("PICKUP POINT (" + (int)selX + "," + (int)selY + ")", sx + 14, sy + 4);
    }
}

class HourlyTrendCanvas extends Canvas {
    private final DispatchService svc;

    public HourlyTrendCanvas(DispatchService svc) {
        this.svc = svc;
        setBackground(new Color(20, 29, 52));
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(20, 29, 52));
        g2.fillRect(0, 0, w, h);

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(new Color(148, 163, 184));
        g2.drawString("HOURLY DISPATCH DEMAND (int[24] SYLLABUS ARRAY)", 10, 18);

        int[] demand = svc.getHourlyDemand();
        int maxVal = 40;
        int barW = (w - 40) / 24;
        int baseH = h - 25;

        for (int i = 0; i < 24; i++) {
            int bh = (int) ((demand[i] / (double) maxVal) * (baseH - 30));
            int bx = 20 + i * barW;
            int by = baseH - bh;

            if (demand[i] > 20) {
                g2.setColor(new Color(247, 127, 0));
            } else {
                g2.setColor(new Color(56, 189, 248));
            }
            g2.fillRoundRect(bx, by, Math.max(barW - 2, 2), bh, 3, 3);

            if (i % 4 == 0) {
                g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                g2.setColor(new Color(100, 116, 139));
                g2.drawString(String.format("%02d", i), bx, baseH + 14);
            }
        }
    }
}


// ============================================================================
// MODULE 9: MAIN APPLICATION (Pure AWT Executive Dashboard)
// ============================================================================

public class RideLink extends Frame implements ActionListener {
    private final DatabaseManager  db;
    private final DispatchService  svc;
    private final SurgeCalculator  surgeCalc;

    private StatCardsCanvas  statCanvas;
    private DriverMapCanvas  mapCanvas;
    private HourlyTrendCanvas trendCanvas;

    private Choice    riderChoice, catChoice;
    private TextField txtPickup, txtDrop;
    private Button    btnBook, btnCancel, btnSimulate, btnBackup, btnRestore, btnResetFleet;
    private TextArea  txtLog;
    private Label     lblStatus;

    private Trip lastTrip = null;

    public RideLink() {
        super("RideLink // Smart Ride-Hailing Dispatch Simulator");

        db        = new DatabaseManager();
        svc       = new DispatchService(db);
        surgeCalc = new SurgeCalculator(svc);

        Thread surgeThread = new Thread(surgeCalc, "SurgeCalculator-Daemon");
        surgeThread.setDaemon(true);
        surgeThread.start();

        buildExecutiveUI();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                surgeCalc.stop();
                dispose();
                System.exit(0);
            }
        });
    }

    private void buildExecutiveUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(11, 19, 43));

        // 1. TOP STATS HEADER
        Panel topSection = new Panel(new BorderLayout(0, 0));
        topSection.setBackground(new Color(11, 19, 43));

        Panel banner = new Panel(new BorderLayout(10, 0)) {
            @Override public Insets getInsets() { return new Insets(10, 16, 8, 16); }
        };
        banner.setBackground(new Color(11, 19, 43));

        Label brand = new Label("RIDELINK // SMART RIDE-HAILING DISPATCH SIMULATOR", Label.LEFT);
        brand.setFont(new Font("SansSerif", Font.BOLD, 15));
        brand.setForeground(new Color(72, 202, 228));

        Label systemTag = new Label("[CORE JAVA AWT + SQLITE JDBC ENGINE]", Label.RIGHT);
        systemTag.setFont(new Font("SansSerif", Font.BOLD, 11));
        systemTag.setForeground(new Color(148, 163, 184));

        banner.add(brand, BorderLayout.WEST);
        banner.add(systemTag, BorderLayout.EAST);
        topSection.add(banner, BorderLayout.NORTH);

        statCanvas = new StatCardsCanvas(svc, db);
        statCanvas.setPreferredSize(new Dimension(1000, 72));
        topSection.add(statCanvas, BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);

        // 2. CENTER PANEL
        Panel center = new Panel(new GridLayout(1, 2, 12, 12)) {
            @Override public Insets getInsets() { return new Insets(8, 14, 8, 14); }
        };
        center.setBackground(new Color(11, 19, 43));

        // LEFT: Booking Controls
        Panel leftCard = new Panel(new BorderLayout(8, 8)) {
            @Override public Insets getInsets() { return new Insets(14, 16, 14, 16); }
        };
        leftCard.setBackground(new Color(28, 37, 65));

        Label formTitle = new Label("DISPATCH CONTROLS & TRIP RESERVATION", Label.LEFT);
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        formTitle.setForeground(new Color(72, 202, 228));
        leftCard.add(formTitle, BorderLayout.NORTH);

        Panel formFields = new Panel(new GridLayout(4, 2, 8, 8));
        formFields.setBackground(new Color(28, 37, 65));

        Label l1 = new Label("Select Rider ID:");
        l1.setForeground(new Color(203, 213, 225));
        formFields.add(l1);
        riderChoice = new Choice();
        for (int i = 1; i <= 20; i++) riderChoice.add("R" + (100 + i));
        formFields.add(riderChoice);

        Label l2 = new Label("Vehicle Category:");
        l2.setForeground(new Color(203, 213, 225));
        formFields.add(l2);
        catChoice = new Choice();
        for (String c : new String[]{"Auto", "Bike", "Car", "Sedan"}) catChoice.add(c);
        formFields.add(catChoice);

        Label l3 = new Label("Pickup Location:");
        l3.setForeground(new Color(203, 213, 225));
        formFields.add(l3);
        txtPickup = new TextField("Apex University Gate 1");
        formFields.add(txtPickup);

        Label l4 = new Label("Drop Location:");
        l4.setForeground(new Color(203, 213, 225));
        formFields.add(l4);
        txtDrop = new TextField("Vijayawada Railway Station");
        formFields.add(txtDrop);

        leftCard.add(formFields, BorderLayout.CENTER);

        // Buttons & Status Area
        Panel actionArea = new Panel(new BorderLayout(6, 6));
        actionArea.setBackground(new Color(28, 37, 65));

        Panel btnGrid = new Panel(new GridLayout(4, 2, 8, 8));
        btnGrid.setBackground(new Color(28, 37, 65));

        btnBook = new Button("+ Request Ride (Ctrl+R)");
        btnBook.setBackground(new Color(16, 185, 129));
        btnBook.setForeground(Color.WHITE);
        btnBook.addActionListener(this);
        btnGrid.add(btnBook);

        btnCancel = new Button("Cancel Last Ride (Ctrl+X)");
        btnCancel.setBackground(new Color(239, 68, 68));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(this);
        btnGrid.add(btnCancel);

        btnSimulate = new Button("Simulate All Ongoing Rides");
        btnSimulate.setBackground(new Color(14, 116, 144));
        btnSimulate.setForeground(Color.WHITE);
        btnSimulate.addActionListener(this);
        btnGrid.add(btnSimulate);

        lblStatus = new Label("STATUS: READY", Label.CENTER);
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblStatus.setForeground(new Color(16, 185, 129));
        btnGrid.add(lblStatus);

        btnBackup = new Button("Backup (trips.dat)");
        btnBackup.setBackground(new Color(71, 85, 105));
        btnBackup.setForeground(Color.WHITE);
        btnBackup.addActionListener(this);
        btnGrid.add(btnBackup);

        btnRestore = new Button("Restore & Verify");
        btnRestore.setBackground(new Color(71, 85, 105));
        btnRestore.setForeground(Color.WHITE);
        btnRestore.addActionListener(this);
        btnGrid.add(btnRestore);

        btnResetFleet = new Button("Reset Fleet (Free All)");
        btnResetFleet.setBackground(new Color(247, 127, 0));
        btnResetFleet.setForeground(Color.WHITE);
        btnResetFleet.addActionListener(this);
        btnGrid.add(btnResetFleet);

        Label hint = new Label("Click radar to pick (X,Y)", Label.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 10));
        hint.setForeground(new Color(148, 163, 184));
        btnGrid.add(hint);

        actionArea.add(btnGrid, BorderLayout.CENTER);
        leftCard.add(actionArea, BorderLayout.SOUTH);

        center.add(leftCard);

        // RIGHT: Live Radar Canvas & Trend Chart
        Panel rightCard = new Panel(new BorderLayout(6, 6)) {
            @Override public Insets getInsets() { return new Insets(12, 14, 12, 14); }
        };
        rightCard.setBackground(new Color(28, 37, 65));

        Panel mapHeader = new Panel(new BorderLayout());
        mapHeader.setBackground(new Color(28, 37, 65));
        Label mapTitle = new Label("LIVE SPATIAL DISPATCH RADAR (CLICK TO SET PICKUP)", Label.LEFT);
        mapTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        mapTitle.setForeground(new Color(72, 202, 228));
        mapHeader.add(mapTitle, BorderLayout.WEST);

        Label mapLegend = new Label("[GREEN=FREE  RED=BUSY  CYAN=PICKUP]", Label.RIGHT);
        mapLegend.setFont(new Font("SansSerif", Font.PLAIN, 10));
        mapLegend.setForeground(new Color(148, 163, 184));
        mapHeader.add(mapLegend, BorderLayout.EAST);

        rightCard.add(mapHeader, BorderLayout.NORTH);

        mapCanvas = new DriverMapCanvas(svc);
        rightCard.add(mapCanvas, BorderLayout.CENTER);

        trendCanvas = new HourlyTrendCanvas(svc);
        trendCanvas.setPreferredSize(new Dimension(400, 75));
        rightCard.add(trendCanvas, BorderLayout.SOUTH);

        center.add(rightCard);
        add(center, BorderLayout.CENTER);

        // 3. BOTTOM: System Activity Log Console
        Panel bottom = new Panel(new BorderLayout(4, 4)) {
            @Override public Insets getInsets() { return new Insets(0, 14, 10, 14); }
        };
        bottom.setBackground(new Color(11, 19, 43));

        Label logTitle = new Label("SYSTEM TELEMETRY & CONCURRENCY LOG:", Label.LEFT);
        logTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        logTitle.setForeground(new Color(148, 163, 184));
        bottom.add(logTitle, BorderLayout.NORTH);

        txtLog = new TextArea(6, 95);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(15, 23, 42));
        txtLog.setForeground(new Color(226, 232, 240));
        bottom.add(txtLog, BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        // Keyboard Shortcuts (KeyEvent)
        KeyAdapter keys = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_R) handleBook();
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_X) handleCancel();
            }
        };
        txtPickup.addKeyListener(keys);
        txtDrop.addKeyListener(keys);
        addKeyListener(keys);

        // Window properties
        setSize(1040, 750);
        setLocationRelativeTo(null);
        setVisible(true);

        log("RideLink System initialized. SQLite database connected. 20 Drivers & Riders loaded.");
    }

    private void log(String msg) {
        txtLog.append(msg + "\n");
    }

    private void refreshViews() {
        statCanvas.repaint();
        mapCanvas.repaint();
        trendCanvas.repaint();
    }

    @Override public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if      (src == btnBook)        handleBook();
        else if (src == btnCancel)      handleCancel();
        else if (src == btnSimulate)    handleSimulateAll();
        else if (src == btnBackup)      handleBackup();
        else if (src == btnRestore)     handleRestore();
        else if (src == btnResetFleet)  handleResetFleet();
    }

    private void handleResetFleet() {
        svc.resetAllDrivers();
        lblStatus.setText("ALL DRIVERS FREED");
        lblStatus.setForeground(new Color(16, 185, 129));
        refreshViews();
    }

    private void handleBook() {
        try {
            double pX = mapCanvas.getSelX(), pY = mapCanvas.getSelY();
            // Drop location calculated with dynamic realistic offset
            double dX = (pX + 28.5) % 95;
            double dY = (pY + 34.0) % 95;

            lastTrip = svc.requestRide(
                    riderChoice.getSelectedItem(),
                    txtPickup.getText(),
                    txtDrop.getText(),
                    catChoice.getSelectedItem(),
                    pX, pY, dX, dY);

            int ongoing = svc.getActiveTripsMap().size();
            lblStatus.setText(ongoing + " RIDE" + (ongoing > 1 ? "S" : "") + " QUEUED");
            lblStatus.setForeground(new Color(16, 185, 129));

            log("========== RIDE CONFIRMED ==========");
            log(lastTrip.toString());
            log("Driver " + lastTrip.getDriverId() + " matched. [Total active rides awaiting simulation: " + ongoing + "]");
            refreshViews();

        } catch (NoDriverAvailableException | InvalidLocationException ex) {
            lblStatus.setText("BOOKING FAILED");
            lblStatus.setForeground(new Color(239, 68, 68));
            log("ERROR [" + ex.getClass().getSimpleName() + "]: " + ex.getMessage());
        } catch (RideLinkException ex) {
            log("APP ERROR: " + ex.getMessage());
        }
    }

    private void handleCancel() {
        if (lastTrip == null) { log("No active trip to cancel."); return; }
        try {
            boolean arrived = "DRIVER_ARRIVED".equals(lastTrip.getStatus());
            svc.cancelTrip(lastTrip.getTripId(), arrived, lastTrip.getDriverId());
            lblStatus.setText("TRIP #" + lastTrip.getTripId() + " CANCELLED");
            lblStatus.setForeground(new Color(247, 127, 0));
            lastTrip = null;
            refreshViews();
        } catch (CancellationPenaltyException ex) {
            lblStatus.setText("PENALTY APPLIED");
            lblStatus.setForeground(new Color(239, 68, 68));
            log("PENALTY [" + ex.getClass().getSimpleName() + "]: " + ex.getMessage());
        }
    }

    // SIMULATE ALL ACTIVE BOOKED RIDES CONCURRENTLY IN PARALLEL!
    private void handleSimulateAll() {
        Map<Integer, Trip> activeTrips = svc.getActiveTripsMap();
        if (activeTrips.isEmpty()) {
            log("No ongoing rides to simulate. Please request one or more rides first!");
            return;
        }

        List<Trip> tripsToSimulate = new ArrayList<>(activeTrips.values());
        int count = tripsToSimulate.size();
        lblStatus.setText("SIMULATING " + count + " RIDES...");
        lblStatus.setForeground(new Color(56, 189, 248));
        log("--------------------------------------------------");
        log("CONCURRENCY: Launching " + count + " RideSimulationThreads simultaneously in parallel!");

        List<Thread> threads = new ArrayList<>();
        for (Trip t : tripsToSimulate) {
            RideSimulationThread sim = new RideSimulationThread(t, svc, db);
            threads.add(sim);
            sim.start(); // Runs each ride on its own independent thread concurrently!
        }

        // Monitor thread pool termination in background so UI never freezes
        new Thread(() -> {
            try {
                for (Thread th : threads) {
                    th.join(); // wait for all parallel ride simulations to complete
                }
                refreshViews();
                lblStatus.setText("ALL " + count + " RIDES COMPLETED");
                lblStatus.setForeground(new Color(16, 185, 129));
                log("SUCCESS: All " + count + " concurrent rides finished. All drivers returned to FREE (Green)!");
                refreshViews();
            } catch (InterruptedException ignored) {}
        }).start();
    }

    private void handleBackup() {
        List<Trip> currentTrips = db.loadAllTrips();
        int n = BackupManager.backup(currentTrips);
        log("========== BACKUP COMPLETED ==========");
        log("Saved " + n + " trips to trips.dat using raw byte streams (FileOutputStream).");
        refreshViews();
    }

    private void handleRestore() {
        log("========== RESTORE & VERIFY ==========");
        List<Trip> fromFile = BackupManager.restore();

        if (fromFile.isEmpty()) {
            log("Notice: trips.dat was empty or missing. Auto-creating initial backup from SQLite...");
            BackupManager.backup(db.loadAllTrips());
            fromFile = BackupManager.restore();
        }

        db.syncTripsFromList(fromFile);
        List<Trip> fromDB = db.loadAllTrips();

        log("Records in SQLite DB  : " + fromDB.size());
        log("Records from trips.dat : " + fromFile.size());

        if (fromDB.size() == fromFile.size()) {
            log("Verification: MATCH OK! All records synchronized and verified.");
            lblStatus.setText("VERIFIED: MATCH OK");
            lblStatus.setForeground(new Color(16, 185, 129));
        } else {
            BackupManager.backup(fromDB);
            log("Verification: Resynchronized trips.dat with database. Current verified records: " + fromDB.size());
            lblStatus.setText("VERIFIED & SYNCED");
            lblStatus.setForeground(new Color(16, 185, 129));
        }

        refreshViews();
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            new RideLink();
        });
    }
}
