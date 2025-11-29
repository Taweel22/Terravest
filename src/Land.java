import java.io.Serializable;

public class Land implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String title;
    private double area;
    private double price;
    private String currency;
    private String region;
    private String location;
    private String purpose;
    private String ownershipType;
    private String legalStatus;
    private String responsibleAuthority;
    private boolean isAvailable;
    private String restrictions;
    private String ownerName;

    public Land(String id, String title, double area, double price, String currency, 
            String region, String location, String purpose) {
    
    // Validate inputs
    if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("ID cannot be empty");
    if (area <= 0 || area > 100000) throw new IllegalArgumentException("Area must be between 0 and 100,000 sqm");
    if (price <= 0) throw new IllegalArgumentException("Price must be greater than 0");
    
    this.id = id;
    this.title = title;
    this.area = area;
    this.price = price;
    this.currency = currency;
    this.region = region;
    this.location = location;
    this.purpose = purpose;
    this.isAvailable = true;
    this.legalStatus = "Pending Verification";
    this.ownershipType = "Private";
    this.responsibleAuthority = "Local Municipality";
    this.restrictions = "None";
    this.ownerName = "Not Specified";
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public double getArea() { return area; }
    public double getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getRegion() { return region; }
    public String getLocation() { return location; }
    public String getPurpose() { return purpose; }
    public String getOwnershipType() { return ownershipType; }
    public String getLegalStatus() { return legalStatus; }
    public String getResponsibleAuthority() { return responsibleAuthority; }
    public boolean isAvailable() { return isAvailable; }
    public String getRestrictions() { return restrictions; }
    public String getOwnerName() { return ownerName; }

    public void setLegalStatus(String status) { this.legalStatus = status; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public void setRestrictions(String restrictions) { this.restrictions = restrictions; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public double getPriceInCurrency(String targetCurrency) {
        if (this.currency.equals(targetCurrency) || "Any".equals(targetCurrency)) return price;
        
        //Conversion rates
        switch (this.currency) {
            case "DOLLAR":
                switch (targetCurrency) {
                    case "JORDANIAN_DINAR": return price * 0.71;
                    case "SHEKEL": return price * 3.65;
                    default: return price;
                }
            case "JORDANIAN_DINAR":
                switch (targetCurrency) {
                    case "DOLLAR": return price * 1.41;
                    case "SHEKEL": return price * 5.15;
                    default: return price;
                }
            case "SHEKEL":
                switch (targetCurrency) {
                    case "DOLLAR": return price * 0.27;
                    case "JORDANIAN_DINAR": return price * 0.19;
                    default: return price;
                }
            default: return price;
        }
    }

    public String toString() {
        return id + "," + title + "," + area + "," + price + "," + currency + "," +
               region + "," + location + "," + purpose + "," + ownershipType + "," +
               legalStatus + "," + responsibleAuthority + "," + isAvailable + "," + 
               restrictions + "," + ownerName ;
    }

    public static Land fromString(String data) {
        String[] parts = data.split(",");
        if (parts.length >= 8) {
            Land land = new Land(parts[0], parts[1], Double.parseDouble(parts[2]), 
                               Double.parseDouble(parts[3]), parts[4], parts[5], parts[6], parts[7]);
            if (parts.length > 8) land.ownershipType = parts[8];
            if (parts.length > 9) land.legalStatus = parts[9];
            if (parts.length > 10) land.responsibleAuthority = parts[10];
            if (parts.length > 11) land.isAvailable = Boolean.parseBoolean(parts[11]);
            if (parts.length > 12) land.restrictions = parts[12];
            if (parts.length > 13) land.ownerName = parts[13];
            return land;
        }
        return null;
    }
    
}