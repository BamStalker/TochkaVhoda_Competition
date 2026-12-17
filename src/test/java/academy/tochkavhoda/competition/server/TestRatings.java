package academy.tochkavhoda.competition.server;

import com.google.gson.Gson;
import academy.tochkavhoda.competition.dto.request.AddApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.ApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.CancelApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.GetApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.LoginDtoRequest;
import academy.tochkavhoda.competition.dto.request.RateApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterExpertDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterParticipantDtoRequest;
import academy.tochkavhoda.competition.dto.request.RemoveRatingDtoRequest;
import academy.tochkavhoda.competition.dto.response.AddApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.ApplicationDtoResponse;
import academy.tochkavhoda.competition.dto.response.ErrorDtoResponse;
import academy.tochkavhoda.competition.dto.response.GetApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.LoginDtoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestRatings {
    private final Gson gson = new Gson();
    private Server server;
    private String participantToken;
    private String mathExpertToken;     // эксперт по математике и информатике
    private String physicsExpertToken;  // эксперт по физике
    private int mathApplicationId;      // заявка: математика, информатика
    private int chemistryApplicationId; // заявка: химия

    @BeforeEach
    public void setUp() {
        server = new Server();
        participantToken = registerParticipantAndLogin("ivanov");
        mathExpertToken = registerExpertAndLogin("petrov", "математика", "информатика");
        physicsExpertToken = registerExpertAndLogin("sidorov", "физика");

        mathApplicationId = addApplication("Проект по математике", "математика", "информатика");
        chemistryApplicationId = addApplication("Проект по химии", "химия");
    }

    // ---------- вспомогательные методы ----------

    private String registerParticipantAndLogin(String login) {
        server.registerParticipant(gson.toJson(
                new RegisterParticipantDtoRequest("Иван", "Иванов", "ООО Ромашка", login, "password1")));
        return loginAndGetToken(login);
    }

    private String registerExpertAndLogin(String login, String... directions) {
        server.registerExpert(gson.toJson(
                new RegisterExpertDtoRequest("Пётр", "Петров", Arrays.asList(directions), login, "password1")));
        return loginAndGetToken(login);
    }

    private String loginAndGetToken(String login) {
        ServerResponse response = server.login(gson.toJson(new LoginDtoRequest(login, "password1")));
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), LoginDtoResponse.class).getToken();
    }

    private int addApplication(String title, String... directions) {
        ServerResponse response = server.addApplications(participantToken, gson.toJson(
                new AddApplicationsDtoRequest(Arrays.asList(
                        new ApplicationDtoRequest(title, "Описание", Arrays.asList(directions), 100000)))));
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), AddApplicationsDtoResponse.class)
                .getApplicationIds().get(0);
    }

    private ServerResponse rate(String token, int applicationId, int rating) {
        return server.rateApplication(token, gson.toJson(new RateApplicationDtoRequest(applicationId, rating)));
    }

    private ServerResponse removeRating(String token, int applicationId) {
        return server.removeRating(token, gson.toJson(new RemoveRatingDtoRequest(applicationId)));
    }

    private ServerResponse getApplications(String token, String... directions) {
        return server.getApplications(token, gson.toJson(new GetApplicationsDtoRequest(Arrays.asList(directions))));
    }

    private List<ApplicationDtoResponse> applicationsOf(ServerResponse response) {
        assertEquals(200, response.getResponseCode());
        return gson.fromJson(response.getResponseData(), GetApplicationsDtoResponse.class).getApplications();
    }

    private void assertError(ServerResponse response, String expectedError) {
        assertEquals(400, response.getResponseCode());
        ErrorDtoResponse error = gson.fromJson(response.getResponseData(), ErrorDtoResponse.class);
        assertEquals(expectedError, error.getError());
    }

    // ---------- поставить оценку ----------

    @Test
    public void testRate() {
        ServerResponse response = rate(mathExpertToken, mathApplicationId, 4);
        assertEquals(200, response.getResponseCode());
        assertEquals("{}", response.getResponseData());
    }

    @Test
    public void testRateInvalidValue() {
        assertError(rate(mathExpertToken, mathApplicationId, 0), "Оценка должна быть от 1 до 5");
        assertError(rate(mathExpertToken, mathApplicationId, 6), "Оценка должна быть от 1 до 5");
        assertError(rate(mathExpertToken, mathApplicationId, -1), "Оценка должна быть от 1 до 5");
    }

    @Test
    public void testRateBoundaryValues() {
        assertEquals(200, rate(mathExpertToken, mathApplicationId, 1).getResponseCode());
        assertEquals(200, rate(mathExpertToken, mathApplicationId, 5).getResponseCode());
    }

    @Test
    public void testRateByParticipant() {
        assertError(rate(participantToken, mathApplicationId, 3), "Эта операция доступна только эксперту");
    }

    @Test
    public void testRateInvalidToken() {
        assertError(rate("unknown-token", mathApplicationId, 3), "Недействительный токен");
    }

    @Test
    public void testRateUnknownApplication() {
        assertError(rate(mathExpertToken, 999, 3), "Заявка не найдена");
    }

    @Test
    public void testRateApplicationOutsideExpertDirections() {
        assertError(rate(mathExpertToken, chemistryApplicationId, 3),
                "Вы не являетесь экспертом по направлениям этой заявки");
        assertError(rate(physicsExpertToken, mathApplicationId, 3),
                "Вы не являетесь экспертом по направлениям этой заявки");
    }

    @Test
    public void testRateInvalidJson() {
        assertError(server.rateApplication(mathExpertToken, "не json"), "Некорректный формат запроса");
    }

    // ---------- изменить и удалить оценку ----------

    @Test
    public void testChangeRating() {
        rate(mathExpertToken, mathApplicationId, 2);
        assertEquals(200, rate(mathExpertToken, mathApplicationId, 5).getResponseCode());

        List<ApplicationDtoResponse> rated = applicationsOf(server.getRatedApplications(mathExpertToken));
        assertEquals(1, rated.size());
        assertEquals(5, rated.get(0).getRating().intValue());
    }

    @Test
    public void testRemoveRating() {
        rate(mathExpertToken, mathApplicationId, 4);
        ServerResponse response = removeRating(mathExpertToken, mathApplicationId);
        assertEquals(200, response.getResponseCode());
        assertEquals("{}", response.getResponseData());
        assertTrue(applicationsOf(server.getRatedApplications(mathExpertToken)).isEmpty());
    }

    @Test
    public void testRemoveRatingTwice() {
        rate(mathExpertToken, mathApplicationId, 4);
        removeRating(mathExpertToken, mathApplicationId);
        assertError(removeRating(mathExpertToken, mathApplicationId), "Оценка не найдена");
    }

    @Test
    public void testRemoveRatingThatWasNeverSet() {
        assertError(removeRating(mathExpertToken, mathApplicationId), "Оценка не найдена");
    }

    @Test
    public void testRemoveRatingByParticipant() {
        assertError(removeRating(participantToken, mathApplicationId), "Эта операция доступна только эксперту");
    }

    @Test
    public void testExpertCannotRemoveForeignRating() {
        String secondMathExpert = registerExpertAndLogin("kuznetsov", "математика");
        rate(mathExpertToken, mathApplicationId, 4);
        assertError(removeRating(secondMathExpert, mathApplicationId), "Оценка не найдена");
        // оценка первого эксперта осталась
        assertEquals(1, applicationsOf(server.getRatedApplications(mathExpertToken)).size());
    }

    // ---------- список заявок по направлениям ----------

    @Test
    public void testGetApplicationsAllExpertDirections() {
        List<ApplicationDtoResponse> list = applicationsOf(getApplications(mathExpertToken));
        assertEquals(1, list.size());
        assertEquals(mathApplicationId, list.get(0).getId());
        assertEquals("Проект по математике", list.get(0).getTitle());
        assertEquals("ООО Ромашка", list.get(0).getFirmName());
        assertNull(list.get(0).getRating());
    }

    @Test
    public void testGetApplicationsWithoutJson() {
        assertEquals(1, applicationsOf(server.getApplications(mathExpertToken, null)).size());
    }

    @Test
    public void testGetApplicationsByOneDirection() {
        assertEquals(1, applicationsOf(getApplications(mathExpertToken, "информатика")).size());
    }

    @Test
    public void testGetApplicationsIgnoresCase() {
        assertEquals(1, applicationsOf(getApplications(mathExpertToken, "МАТЕМАТИКА")).size());
    }

    @Test
    public void testGetApplicationsNothingMatches() {
        assertTrue(applicationsOf(getApplications(physicsExpertToken)).isEmpty());
    }

    @Test
    public void testGetApplicationsDirectionNotOfExpert() {
        assertError(getApplications(mathExpertToken, "химия"),
                "Вы не являетесь экспертом по одному из указанных направлений");
        assertError(getApplications(mathExpertToken, "математика", "химия"),
                "Вы не являетесь экспертом по одному из указанных направлений");
    }

    @Test
    public void testGetApplicationsBlankDirection() {
        assertError(getApplications(mathExpertToken, " "), "Список направлений не должен быть пустым");
    }

    @Test
    public void testGetApplicationsByParticipant() {
        assertError(getApplications(participantToken), "Эта операция доступна только эксперту");
    }

    @Test
    public void testGetApplicationsInvalidToken() {
        assertError(getApplications("unknown-token"), "Недействительный токен");
    }

    // ---------- список оценённых заявок ----------

    @Test
    public void testGetRatedApplications() {
        int secondMath = addApplication("Ещё математика", "математика");
        rate(mathExpertToken, secondMath, 3);
        rate(mathExpertToken, mathApplicationId, 5);

        List<ApplicationDtoResponse> rated = applicationsOf(server.getRatedApplications(mathExpertToken));
        assertEquals(2, rated.size());
        assertEquals(mathApplicationId, rated.get(0).getId());
        assertEquals(5, rated.get(0).getRating().intValue());
        assertEquals(secondMath, rated.get(1).getId());
        assertEquals(3, rated.get(1).getRating().intValue());
    }

    @Test
    public void testGetRatedApplicationsOnlyOwnRatings() {
        rate(mathExpertToken, mathApplicationId, 5);
        assertTrue(applicationsOf(server.getRatedApplications(physicsExpertToken)).isEmpty());
    }

    @Test
    public void testGetRatedApplicationsEmpty() {
        assertTrue(applicationsOf(server.getRatedApplications(mathExpertToken)).isEmpty());
    }

    @Test
    public void testGetRatedApplicationsByParticipant() {
        assertError(server.getRatedApplications(participantToken), "Эта операция доступна только эксперту");
    }

    // ---------- связь с отменой заявки ----------

    @Test
    public void testCancelApplicationRemovesItsRatings() {
        rate(mathExpertToken, mathApplicationId, 4);
        ServerResponse cancel = server.cancelApplication(participantToken,
                gson.toJson(new CancelApplicationDtoRequest(mathApplicationId)));
        assertEquals(200, cancel.getResponseCode());

        assertTrue(applicationsOf(server.getRatedApplications(mathExpertToken)).isEmpty());
        assertTrue(applicationsOf(getApplications(mathExpertToken)).isEmpty());
        assertError(rate(mathExpertToken, mathApplicationId, 4), "Заявка не найдена");
    }
}
