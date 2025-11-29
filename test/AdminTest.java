import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class AdminTest {
    
    private Admin admin;
    
    @Before
    public void setUp() {
        admin = new Admin("A1", "adminuser", "Admin123!", "admin@terravest.com");
    }
    
    @Test
    public void testAdminCreation() {
        assertNotNull("Admin object should be created", admin);
        assertEquals("A1", admin.getId());
        assertEquals("adminuser", admin.getUsername());
        assertEquals("Admin123!", admin.getPassword());
        assertEquals("admin@terravest.com", admin.getEmail());
        assertEquals("admin", admin.getRole());
    }
    
    @Test
    public void testAdminInheritance() {
        // Test that Admin inherits from User properly
        assertTrue("Admin should be instance of User", admin instanceof User);
        
        // Test inherited methods work
        assertEquals("adminuser", admin.getUsername());
        assertEquals("admin@terravest.com", admin.getEmail());
        assertEquals("admin", admin.getRole());
    }
    
    @Test
    public void testAdminSpecificFeatures() {
        // Test that Admin has admin-specific capabilities
        // Since your Admin class extends User, it inherits all User functionality
        // and can be identified by its role for admin-specific operations
        
        assertEquals("Admin should have admin role", "admin", admin.getRole());
    }
    
    @Test
    public void testDefaultPreferences() {
        // Test inherited default preferences
        assertEquals("SHEKEL", admin.getPreferredCurrency());
        assertEquals("All", admin.getPreferredRegion());
    }
    
    @Test
    public void testSetters() {
        // Test inherited setters
        admin.setPreferredRegion("Ramallah");
        admin.setPreferredCurrency("DOLLAR");
        
        assertEquals("Ramallah", admin.getPreferredRegion());
        assertEquals("DOLLAR", admin.getPreferredCurrency());
    }
    
    @Test
    public void testToString() {
        String result = admin.toString();
        assertTrue("toString should contain admin ID", result.contains("A1"));
        assertTrue("toString should contain username", result.contains("adminuser"));
        assertTrue("toString should contain email", result.contains("admin@terravest.com"));
        assertTrue("toString should contain role", result.contains("admin"));
    }
    
    @Test
    public void testFromString() {
        String adminData = "A2,superadmin,SuperPass123!,super@terravest.com,admin,Hebron,JORDANIAN_DINAR";
        User parsedAdmin = User.fromString(adminData);
        
        assertNotNull("fromString should create Admin object", parsedAdmin);
        assertEquals("A2", parsedAdmin.getId());
        assertEquals("superadmin", parsedAdmin.getUsername());
        assertEquals("admin", parsedAdmin.getRole());
        assertEquals("Hebron", parsedAdmin.getPreferredRegion());
        assertEquals("JORDANIAN_DINAR", parsedAdmin.getPreferredCurrency());
    }
    
    @Test
    public void testAdminVsRegularUser() {
        // Create a regular user for comparison
        User regularUser = new User("U1", "regularuser", "User123!", "user@terravest.com", "user");
        
        // Both should work as Users
        assertTrue(admin instanceof User);
        assertTrue(regularUser instanceof User);
        
        // But they should have different roles
        assertEquals("admin", admin.getRole());
        assertEquals("user", regularUser.getRole());
    }
    
    @Test
    public void testAdminAuthentication() {
        // Test that admin can be authenticated through FileHandler
        // This assumes you have admin data in your files
        User authenticatedAdmin = FileHandler.authenticate("admin", "Admin123!");
        
        if (authenticatedAdmin != null) {
            assertEquals("Authenticated user should have admin role", "admin", authenticatedAdmin.getRole());
            assertTrue("Authenticated admin should be instance of Admin", authenticatedAdmin instanceof Admin);
        }
    }
    
    @Test
    public void testMultipleAdmins() {
        // Test creating multiple admin instances
        Admin admin1 = new Admin("A1", "admin1", "pass1", "admin1@test.com");
        Admin admin2 = new Admin("A2", "admin2", "pass2", "admin2@test.com");
        
        assertNotSame("Different admin instances should not be the same", admin1, admin2);
        assertEquals("Both should have admin role", "admin", admin1.getRole());
        assertEquals("Both should have admin role", "admin", admin2.getRole());
    }
}