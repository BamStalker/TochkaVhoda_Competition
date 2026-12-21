package academy.tochkavhoda.competition.server;

import com.google.gson.Gson;
import academy.tochkavhoda.competition.dto.request.AddApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.ApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.CancelApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.FinishCompetitionDtoRequest;
import academy.tochkavhoda.competition.dto.request.GetApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.LoginDtoRequest;
import academy.tochkavhoda.competition.dto.request.RateApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterExpertDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterParticipantDtoRequest;
import academy.tochkavhoda.competition.dto.request.RemoveRatingDtoRequest;
import academy.tochkavhoda.competition.dto.response.AddApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.ApplicationDtoResponse;
import academy.tochkavhoda.competition.dto.response.CompetitionResultDtoResponse;
import academy.tochkavhoda.competition.dto.response.ErrorDtoResponse;
import academy.tochkavhoda.competition.dto.response.GrantedApplicationDtoResponse;
import academy.tochkavhoda.competition.dto.response.GetApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.LoginDtoResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Помощник для тестов: ведёт себя как клиент сервера. Формирует json через DTO,
 * вызывает методы Server и разбирает ответы. Это не тест (имя не начинается с Test).
 */
public class ClientHelper {
    public final Gson gson = new Gson();
    public final Server server;

    public ClientHelper(Server server) {
        this.server = server;
    }

    // ---------- пользователи ----------

    public String registerParticipantAndLogin(String login) {
        ServerResponse response = server.registerParticipant(gson.toJson(
                new RegisterParticipantDtoRequest("Иван", "Иванов", "ООО Ромашка", login, "password1")));
        assertEquals(200, response.getResponseCode());
        return loginAndGetToken(login);
    }

    public String registerExpertAndLogin(String login, String... directions) {
        ServerResponse response = server.registerExpert(gson.toJson(
                new RegisterExpertDtoRequest("Пётр", "Петров", Arrays.asList(directions), login, "password1")));
        assertEquals(200, response.getResponseCode());
        return loginAndGetToken(login);
    }

    public ServerResponse login(String login) {
        return server.login(gson.toJson(new LoginDtoRequest(login, "password1")));
    }

    public String loginAndGetToken(String login) {
        ServerResponse response = login(login);
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), LoginDtoResponse.class).getToken();
    }

    public ServerResponse registerParticipant(String login) {
        return server.registerParticipant(gson.toJson(
                new RegisterParticipantDtoRequest("Иван", "Иванов", "ООО Ромашка", login, "password1")));
    }

    public ServerResponse registerExpert(String login, String... directions) {
        return server.registerExpert(gson.toJson(
                new RegisterExpertDtoRequest("Пётр", "Петров", Arrays.asList(directions), login, "password1")));
    }

    // ---------- заявки ----------

    /** Добавляет одну заявку и возвращает её id. */
    public int addApplication(String token, String title, int amount, String... directions) {
        ServerResponse response = server.addApplications(token, gson.toJson(
                new AddApplicationsDtoRequest(Arrays.asList(
                        new ApplicationDtoRequest(title, "Описание", Arrays.asList(directions), amount)))));
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), AddApplicationsDtoResponse.class)
                .getApplicationIds().get(0);
    }

    public ServerResponse addApplicationRaw(String token, String title, int amount, String... directions) {
        return server.addApplications(token, gson.toJson(
                new AddApplicationsDtoRequest(Arrays.asList(
                        new ApplicationDtoRequest(title, "Описание", Arrays.asList(directions), amount)))));
    }

    public ServerResponse cancel(String token, int applicationId) {
        return server.cancelApplication(token, gson.toJson(new CancelApplicationDtoRequest(applicationId)));
    }

    // ---------- оценки и списки ----------

    public ServerResponse rate(String token, int applicationId, int rating) {
        return server.rateApplication(token, gson.toJson(new RateApplicationDtoRequest(applicationId, rating)));
    }

    public ServerResponse removeRating(String token, int applicationId) {
        return server.removeRating(token, gson.toJson(new RemoveRatingDtoRequest(applicationId)));
    }

    public ServerResponse getApplications(String token, String... directions) {
        return server.getApplications(token, gson.toJson(new GetApplicationsDtoRequest(Arrays.asList(directions))));
    }

    public List<ApplicationDtoResponse> applicationsOf(ServerResponse response) {
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), GetApplicationsDtoResponse.class).getApplications();
    }

    public List<Integer> idsOf(List<ApplicationDtoResponse> applications) {
        List<Integer> ids = new ArrayList<>();
        for (ApplicationDtoResponse application : applications) {
            ids.add(application.getId());
        }
        return ids;
    }

    // ---------- итоги ----------

    public ServerResponse finish(String token, int fund, double threshold) {
        return server.finishCompetition(token, gson.toJson(new FinishCompetitionDtoRequest(fund, threshold)));
    }

    public CompetitionResultDtoResponse resultOf(ServerResponse response) {
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), CompetitionResultDtoResponse.class);
    }

    /** id заявок, получивших грант, в порядке ранжирования. */
    public List<Integer> grantedIds(CompetitionResultDtoResponse result) {
        List<Integer> ids = new ArrayList<>();
        for (GrantedApplicationDtoResponse grant : result.getGrants()) {
            ids.add(grant.getApplicationId());
        }
        return ids;
    }

    // ---------- проверка ошибок ----------

    public void assertError(ServerResponse response, String expectedError) {
        assertEquals(400, response.getResponseCode());
        ErrorDtoResponse error = gson.fromJson(response.getResponseData(), ErrorDtoResponse.class);
        assertEquals(expectedError, error.getError());
    }
}
