package academy.tochkavhoda.competition.model;

/** Заявка, получившая грант, и её средняя оценка на момент подведения итогов. */
public class Grant {
    private Application application;
    private double averageRating;

    public Grant(Application application, double averageRating) {
        this.application = application;
        this.averageRating = averageRating;
    }

    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }
    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
}
