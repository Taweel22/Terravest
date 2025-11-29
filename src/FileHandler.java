import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String USERS_FILE = "data/users.txt";
    private static final String LANDS_FILE = "data/lands.txt";
    private static final String HISTORY_FILE = "data/search_history.txt";
    private static final String EVALUATIONS_FILE = "data/evaluations.txt";
    
    // User management
    public static void saveUsers(List<User> users) {
        saveToFile(users, USERS_FILE);
    }
    
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        List<String> lines = readFromFile(USERS_FILE);
        
        for (String line : lines) {
            User user = User.fromString(line);
            if (user != null) {
                users.add(user);
            }
        }
        return users;
    }
    
    public static void addUser(User user) {
        appendToFile(user.toString(), USERS_FILE);
    }
    
    // Save lands to file
    public static void saveLands(List<Land> lands) {
        saveToFile(lands, LANDS_FILE);
    }
    
    // Load lands from file
    public static List<Land> loadLands() {
        List<Land> lands = new ArrayList<>();
        List<String> lines = readFromFile(LANDS_FILE);
        
        for (String line : lines) {
            Land land = Land.fromString(line);
            if (land != null) {
                lands.add(land);
            }
        }
        return lands;
    }
    
    public static void addLand(Land land) {
        appendToFile(land.toString(), LANDS_FILE);
    }
    
    // Delete land functionality
    public static boolean deleteLand(String landId) {
        List<Land> lands = loadLands();
        boolean found = false;
        
        for (int i = 0; i < lands.size(); i++) {
            if (lands.get(i).getId().equals(landId)) {
                lands.remove(i);
                found = true;
                break;
            }
        }
        
        if (found) {
            saveLands(lands);
            return true;
        }
        return false;
    }
    
    // Update land functionality
    public static boolean updateLand(Land updatedLand) {
        List<Land> lands = loadLands();
        boolean found = false;
        
        for (int i = 0; i < lands.size(); i++) {
            if (lands.get(i).getId().equals(updatedLand.getId())) {
                lands.set(i, updatedLand);
                found = true;
                break;
            }
        }
        
        if (found) {
            saveLands(lands);
            return true;
        }
        return false;
    }
    
    // Get land by ID
    public static Land getLandById(String landId) {
        List<Land> lands = loadLands();
        for (Land land : lands) {
            if (land.getId().equals(landId)) {
                return land;
            }
        }
        return null;
    }
    
    // Generic file operations
    public static void saveToFile(List<?> items, String filename) {
        createDataDirectory();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Object item : items) {
                writer.println(item.toString());
            }
        } catch (IOException e) {
            System.err.println("Error saving to file: " + e.getMessage());
        }
    }

    public static List<String> readFromFile(String filename) {
        createDataDirectory();
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading from file: " + e.getMessage());
        }
        return lines;
    }

    public static void appendToFile(String data, String filename) {
        createDataDirectory();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, true))) {
            writer.println(data);
        } catch (IOException e) {
            System.err.println("Error appending to file: " + e.getMessage());
        }
    }
    
    private static void createDataDirectory() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        
        // Create files if they don't exist
        try {
            new File(USERS_FILE).createNewFile();
            new File(LANDS_FILE).createNewFile();
            new File(HISTORY_FILE).createNewFile();
            new File(EVALUATIONS_FILE).createNewFile();
        } catch (IOException e) {
            System.err.println("Error creating data files: " + e.getMessage());
        }
    }
    
    // Authentication
    public static User authenticate(String username, String password) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
    
    public static boolean register(User newUser) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equals(newUser.getUsername())) {
                return false;
            }
        }
        addUser(newUser);
        return true;
    }
    
    // Data layer
    public static List<Land> searchLands(SearchCriteria criteria) {
        List<Land> allLands = loadLands();
        List<Land> results = new ArrayList<>();
        
        for (Land land : allLands) {
            if (matchesCriteria(land, criteria)) {
                results.add(land);
            }
        }
        return results;
    }
    
    private static boolean matchesCriteria(Land land, SearchCriteria criteria) {
        // FIXED: Check if region is not null and not "All" before comparing
        if (criteria.getRegion() != null && !criteria.getRegion().equals("All")) {
            if (land.getRegion() == null || !land.getRegion().equalsIgnoreCase(criteria.getRegion())) {
                return false;
            }
        }

        // Convert land price to preferred currency for comparison
        double landPriceInPreferredCurrency = land.getPriceInCurrency(criteria.getCurrency());

        // Check price range
        if (criteria.getMinPrice() != null && landPriceInPreferredCurrency < criteria.getMinPrice()) {
            return false;
        }
        if (criteria.getMaxPrice() != null && landPriceInPreferredCurrency > criteria.getMaxPrice()) {
            return false;
        }

        // Check area range
        if (criteria.getMinArea() != null && land.getArea() < criteria.getMinArea()) {
            return false;
        }
        if (criteria.getMaxArea() != null && land.getArea() > criteria.getMaxArea()) {
            return false;
        }

        // FIXED: Check purpose with null safety
        if (criteria.getPurpose() != null && !criteria.getPurpose().isEmpty() && 
            !criteria.getPurpose().equals("All")) {
            if (land.getPurpose() == null || !land.getPurpose().equalsIgnoreCase(criteria.getPurpose())) {
                return false;
            }
        }

        // FIXED: Check location with null safety
        if (criteria.getLocation() != null && !criteria.getLocation().isEmpty()) {
            if (land.getLocation() == null || 
                !land.getLocation().toLowerCase().contains(criteria.getLocation().toLowerCase())) {
                return false;
            }
        }

        // Check availability
        return land.isAvailable();
    }
    
    // History and evaluation logging (for future enhancements)
    public static void logSearch(String username, SearchCriteria criteria, int resultsCount) {
        String logEntry = String.format("%s|%s|%s|%d", 
            new java.util.Date(), username, criteriaToString(criteria), resultsCount);
        appendToFile(logEntry, HISTORY_FILE);
    }
    
    public static void logEvaluation(String username, Land land, double score, boolean suitable) {
        String logEntry = String.format("%s|%s|%s|%.2f|%s", 
            new java.util.Date(), username, land.getId(), score, suitable);
        appendToFile(logEntry, EVALUATIONS_FILE);
    }
    
    private static String criteriaToString(SearchCriteria criteria) {
        StringBuilder sb = new StringBuilder();
        if (criteria.getRegion() != null && !criteria.getRegion().equals("All")) {
            sb.append("Region:").append(criteria.getRegion()).append(";");
        }
        if (criteria.getPurpose() != null && !criteria.getPurpose().isEmpty()) {
            sb.append("Purpose:").append(criteria.getPurpose()).append(";");
        }
        if (criteria.getMinPrice() != null) {
            sb.append("MinPrice:").append(criteria.getMinPrice()).append(";");
        }
        if (criteria.getMaxPrice() != null) {
            sb.append("MaxPrice:").append(criteria.getMaxPrice()).append(";");
        }
        if (criteria.getMinArea() != null) {
            sb.append("MinArea:").append(criteria.getMinArea()).append(";");
        }
        if (criteria.getMaxArea() != null) {
            sb.append("MaxArea:").append(criteria.getMaxArea()).append(";");
        }
        return sb.toString();
    }
    
    // Statistics and reporting (for future enhancements)
    public static int getTotalLands() {
        return loadLands().size();
    }
    
    public static int getTotalUsers() {
        return loadUsers().size();
    }
    
    public static List<Land> getLandsByRegion(String region) {
        List<Land> allLands = loadLands();
        List<Land> results = new ArrayList<>();
        for (Land land : allLands) {
            if (land.getRegion() != null && land.getRegion().equalsIgnoreCase(region)) {
                results.add(land);
            }
        }
        return results;
    }
    
    public static List<Land> getLandsByPurpose(String purpose) {
        List<Land> allLands = loadLands();
        List<Land> results = new ArrayList<>();
        for (Land land : allLands) {
            if (land.getPurpose() != null && land.getPurpose().equalsIgnoreCase(purpose)) {
                results.add(land);
            }
        }
        return results;
    }
    
    // Data validation methods
    public static boolean isUsernameAvailable(String username) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isEmailAvailable(String email) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return false;
            }
        }
        return true;
    }
    
    // Backup and restore functionality (for future enhancements)
    public static boolean backupData(String backupPath) {
        try {
            File backupDir = new File(backupPath);
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            copyFile(USERS_FILE, backupPath + "/users_backup.txt");
            copyFile(LANDS_FILE, backupPath + "/lands_backup.txt");
            copyFile(HISTORY_FILE, backupPath + "/history_backup.txt");
            copyFile(EVALUATIONS_FILE, backupPath + "/evaluations_backup.txt");
            
            return true;
        } catch (IOException e) {
            System.err.println("Backup failed: " + e.getMessage());
            return false;
        }
    }
    
    private static void copyFile(String sourcePath, String destPath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(sourcePath));
             PrintWriter writer = new PrintWriter(new FileWriter(destPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(line);
            }
        }
    }
    
    // Data cleanup (remove duplicate or invalid entries)
    public static void cleanupData() {
        cleanupUsers();
        cleanupLands();
    }
    
    private static void cleanupUsers() {
        List<User> users = loadUsers();
        List<User> cleanedUsers = new ArrayList<>();
        List<String> usernames = new ArrayList<>();
        
        for (User user : users) {
            if (!usernames.contains(user.getUsername()) && isValidUser(user)) {
                cleanedUsers.add(user);
                usernames.add(user.getUsername());
            }
        }
        
        if (cleanedUsers.size() != users.size()) {
            saveUsers(cleanedUsers);
            System.out.println("User data cleaned: removed " + (users.size() - cleanedUsers.size()) + " duplicate/invalid entries");
        }
    }
    
    private static void cleanupLands() {
        List<Land> lands = loadLands();
        List<Land> cleanedLands = new ArrayList<>();
        List<String> landIds = new ArrayList<>();
        
        for (Land land : lands) {
            if (!landIds.contains(land.getId()) && isValidLand(land)) {
                cleanedLands.add(land);
                landIds.add(land.getId());
            }
        }
        
        if (cleanedLands.size() != lands.size()) {
            saveLands(cleanedLands);
            System.out.println("Land data cleaned: removed " + (lands.size() - cleanedLands.size()) + " duplicate/invalid entries");
        }
    }
    
    private static boolean isValidUser(User user) {
        return user != null && 
               user.getUsername() != null && !user.getUsername().trim().isEmpty() &&
               user.getPassword() != null && !user.getPassword().trim().isEmpty() &&
               user.getEmail() != null && !user.getEmail().trim().isEmpty();
    }
    
    private static boolean isValidLand(Land land) {
        return land != null &&
               land.getId() != null && !land.getId().trim().isEmpty() &&
               land.getTitle() != null && !land.getTitle().trim().isEmpty() &&
               land.getArea() > 0 &&
               land.getPrice() >= 0;
    }
}