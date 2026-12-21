package academy.tochkavhoda.competition.dto.request;

public class FinishCompetitionDtoRequest {
    private int fund;
    private double threshold;

    public FinishCompetitionDtoRequest(int fund, double threshold) {
        this.fund = fund;
        this.threshold = threshold;
    }

    public int getFund() { return fund; }
    public void setFund(int fund) { this.fund = fund; }
    public double getThreshold() { return threshold; }
    public void setThreshold(double threshold) { this.threshold = threshold; }
}
