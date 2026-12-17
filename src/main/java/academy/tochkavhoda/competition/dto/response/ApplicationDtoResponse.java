package academy.tochkavhoda.competition.dto.response;

import java.util.List;

public class ApplicationDtoResponse {
    private int id;
    private String title;
    private String description;
    private List<String> directions;
    private int amount;
    private String firmName;
    private Integer rating; // оценка эксперта, null (в json отсутствует) если не оценивалась или не применимо

    public ApplicationDtoResponse(int id, String title, String description, List<String> directions,
                                  int amount, String firmName, Integer rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.directions = directions;
        this.amount = amount;
        this.firmName = firmName;
        this.rating = rating;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getDirections() { return directions; }
    public void setDirections(List<String> directions) { this.directions = directions; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
    public String getFirmName() { return firmName; }
    public void setFirmName(String firmName) { this.firmName = firmName; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
}
