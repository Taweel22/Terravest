import java.io.Serializable;

public class SearchCriteria implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String region;
    private String purpose;
    private String currency;
    private Double minPrice;
    private Double maxPrice;
    private Double minArea;
    private Double maxArea;
    private String location;

    public SearchCriteria() {
        this.currency = "Any";
        this.region = "All";
        this.purpose = "All";
    }

    // Getters and Setters
    public Double getMinPrice() { return minPrice; }
    public Double getMaxPrice() { return maxPrice; }
    public Double getMinArea() { return minArea; }
    public Double getMaxArea() { return maxArea; }
    public String getPurpose() { return purpose; }
    public String getRegion() { return region; }
    public String getCurrency() { return currency; }
    public String getLocation() { return location; }

    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
    public void setMinArea(Double minArea) { this.minArea = minArea; }
    public void setMaxArea(Double maxArea) { this.maxArea = maxArea; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setRegion(String region) { this.region = region; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setLocation(String location) { this.location = location; }

    public boolean isEmpty() {
        return minPrice == null && maxPrice == null && minArea == null && 
               maxArea == null && purpose == null && region.equals("All") && location == null;
    }
}