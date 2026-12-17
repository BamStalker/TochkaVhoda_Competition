package academy.tochkavhoda.competition.model;

/** Оценка эксперта для заявки. */
public class Rating {
    private Application application;
    private Expert expert;
    private int value;

    public Rating(Application application, Expert expert, int value) {
        this.application = application;
        this.expert = expert;
        this.value = value;
    }

    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }
    public Expert getExpert() { return expert; }
    public void setExpert(Expert expert) { this.expert = expert; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
}
