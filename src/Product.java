public class Product {
    private int id;
    private String name;
    private String category;
    private String color;
    private String season; // Yazlık, Kışlık, Baharlık

    public Product(int id, String name, String category, String color, String season) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.color = color;
        this.season = season;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getColor() { return color; }
    public String getSeason() { return season; }

    @Override
    public String toString() {
        return String.format("ID: %d | %-18s | %-12s | %-10s | Mevsim: %-7s", id, name, category, color, season);
    }
}