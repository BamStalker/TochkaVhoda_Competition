package academy.tochkavhoda.competition.dto.request;

import java.util.List;

public class GetApplicationsDtoRequest {
    private List<String> directions; // если не указан или пуст, берутся все направления эксперта

    public GetApplicationsDtoRequest(List<String> directions) {
        this.directions = directions;
    }

    public List<String> getDirections() { return directions; }
    public void setDirections(List<String> directions) { this.directions = directions; }
}
