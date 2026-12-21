package academy.tochkavhoda.competition.model;

import java.util.List;

/** Итоги конкурса: заявки, получившие гранты (в порядке ранжирования), и нераспределённый остаток фонда. */
public class CompetitionResult {
    private List<Grant> grants;
    private int remainingFund;

    public CompetitionResult(List<Grant> grants, int remainingFund) {
        this.grants = grants;
        this.remainingFund = remainingFund;
    }

    public List<Grant> getGrants() { return grants; }
    public void setGrants(List<Grant> grants) { this.grants = grants; }
    public int getRemainingFund() { return remainingFund; }
    public void setRemainingFund(int remainingFund) { this.remainingFund = remainingFund; }
}
