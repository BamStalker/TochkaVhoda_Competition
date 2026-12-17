package academy.tochkavhoda.competition.dto.response;

import java.util.List;

public class GetApplicationsDtoResponse {
    private List<ApplicationDtoResponse> applications;

    public GetApplicationsDtoResponse(List<ApplicationDtoResponse> applications) {
        this.applications = applications;
    }

    public List<ApplicationDtoResponse> getApplications() { return applications; }
    public void setApplications(List<ApplicationDtoResponse> applications) { this.applications = applications; }
}
