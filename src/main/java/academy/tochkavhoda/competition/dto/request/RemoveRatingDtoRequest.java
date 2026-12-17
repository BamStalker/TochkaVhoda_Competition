package academy.tochkavhoda.competition.dto.request;

public class RemoveRatingDtoRequest {
    private int applicationId;

    public RemoveRatingDtoRequest(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }
}
