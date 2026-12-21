package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.database.Database;

/**
 * Точка входа сервера. Все методы возвращают ServerResponse (код 200 или 400 и json в responseData).
 * Сам Server только перенаправляет вызовы в API-классы по областям.
 */
public class Server {
    private final UserApi userApi = new UserApi();
    private final ApplicationApi applicationApi = new ApplicationApi();
    private final ExpertApi expertApi = new ExpertApi();
    private final CompetitionApi competitionApi = new CompetitionApi();

    /** Создание сервера начинает работу с пустой "базой данных". */
    public Server() {
        Database.getInstance().clear();
    }

    // ---------- пользователи ----------

    public ServerResponse registerParticipant(String requestJsonString) {
        return userApi.registerParticipant(requestJsonString);
    }

    public ServerResponse registerExpert(String requestJsonString) {
        return userApi.registerExpert(requestJsonString);
    }

    public ServerResponse login(String requestJsonString) {
        return userApi.login(requestJsonString);
    }

    public ServerResponse logout(String token) {
        return userApi.logout(token);
    }

    public ServerResponse leaveParticipant(String token) {
        return userApi.leaveParticipant(token);
    }

    public ServerResponse leaveExpert(String token) {
        return userApi.leaveExpert(token);
    }

    // ---------- заявки (участник) ----------

    public ServerResponse addApplications(String token, String requestJsonString) {
        return applicationApi.addApplications(token, requestJsonString);
    }

    public ServerResponse cancelApplication(String token, String requestJsonString) {
        return applicationApi.cancelApplication(token, requestJsonString);
    }

    // ---------- оценки и списки (эксперт) ----------

    public ServerResponse rateApplication(String token, String requestJsonString) {
        return expertApi.rateApplication(token, requestJsonString);
    }

    public ServerResponse removeRating(String token, String requestJsonString) {
        return expertApi.removeRating(token, requestJsonString);
    }

    public ServerResponse getApplications(String token, String requestJsonString) {
        return expertApi.getApplications(token, requestJsonString);
    }

    public ServerResponse getRatedApplications(String token) {
        return expertApi.getRatedApplications(token);
    }

    // ---------- итоги ----------

    public ServerResponse finishCompetition(String token, String requestJsonString) {
        return competitionApi.finishCompetition(token, requestJsonString);
    }

    public ServerResponse getResults(String token) {
        return competitionApi.getResults(token);
    }
}
