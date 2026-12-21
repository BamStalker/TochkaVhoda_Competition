package academy.tochkavhoda.competition.dto.response;

import java.util.List;

public class CompetitionResultDtoResponse {
    private List<GrantedApplicationDtoResponse> grants;
    private int remainingFund;

    public CompetitionResultDtoResponse(List<GrantedApplicationDtoResponse> grants, int remainingFund) {
        this.grants = grants;
        this.remainingFund = remainingFund;
    }

    public List<GrantedApplicationDtoResponse> getGrants() { return grants; }
    public void setGrants(List<GrantedApplicationDtoResponse> grants) { this.grants = grants; }
    public int getRemainingFund() { return remainingFund; }
    public void setRemainingFund(int remainingFund) { this.remainingFund = remainingFund; }
}
