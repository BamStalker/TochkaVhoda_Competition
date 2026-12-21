package academy.tochkavhoda.competition.server;

import com.google.gson.Gson;
import academy.tochkavhoda.competition.dto.request.AddApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.ApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.response.AddApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.ApplicationDtoResponse;
import academy.tochkavhoda.competition.dto.response.CompetitionResultDtoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Интеграционные тесты: целые сценарии работы с сервером от регистрации до подведения итогов. */
public class TestIntegration {
    private static final String FINISHED_ERROR = "Итоги уже подведены: приём заявок и оценок прекращён";
    private static final String NOT_EXPERT_IN_DIRECTIONS = "Вы не являетесь экспертом по направлениям этой заявки";

    private Server server;
    private ClientHelper client;

    @BeforeEach
    public void setUp() {
        server = new Server();
        client = new ClientHelper(server);
    }

    private void assertRated(String expertToken, int... idsAndRatings) {
        // пары (id заявки, оценка) в порядке возрастания id заявки
        List<ApplicationDtoResponse> rated = client.applicationsOf(server.getRatedApplications(expertToken));
        assertEquals(idsAndRatings.length / 2, rated.size());
        for (int i = 0; i < rated.size(); i++) {
            assertEquals(idsAndRatings[2 * i], rated.get(i).getId());
            assertEquals(idsAndRatings[2 * i + 1], rated.get(i).getRating().intValue());
        }
    }

    /**
     * Большой сценарий: 3 участника, 3 эксперта, заявки по разным направлениям, оценки с изменениями
     * и удалениями, отмена заявки, выход участника и эксперта, затем подведение итогов.
     */
    @Test
    public void testFullCompetitionScenario() {
        // ---- регистрация и вход ----
        String p1 = client.registerParticipantAndLogin("ivanov");
        String p2 = client.registerParticipantAndLogin("smirnov");
        String p3 = client.registerParticipantAndLogin("kuznetsov");
        String expertMath = client.registerExpertAndLogin("math", "математика", "информатика");
        String expertPhysics = client.registerExpertAndLogin("physics", "физика");
        String expertBoth = client.registerExpertAndLogin("both", "математика", "физика");

        // ---- заявки ----
        int a1 = client.addApplication(p1, "Алгоритмы", 500, "информатика");
        int a2 = client.addApplication(p1, "Матмодель", 300, "математика", "физика");
        int a3 = client.addApplication(p2, "Оптика", 200, "физика");
        int a4 = client.addApplication(p2, "Криптография", 400, "математика");
        int a5 = client.addApplication(p3, "Химия", 100, "химия");

        // ---- каждому эксперту видны только заявки по его направлениям ----
        assertEquals(Arrays.asList(a1, a2, a4), client.idsOf(client.applicationsOf(client.getApplications(expertMath))));
        assertEquals(Arrays.asList(a2, a3), client.idsOf(client.applicationsOf(client.getApplications(expertPhysics))));
        assertEquals(Arrays.asList(a2, a3, a4), client.idsOf(client.applicationsOf(client.getApplications(expertBoth))));
        assertEquals(Collections.singletonList(a1),
                client.idsOf(client.applicationsOf(client.getApplications(expertMath, "информатика"))));
        client.assertError(client.getApplications(expertPhysics, "математика"),
                "Вы не являетесь экспертом по одному из указанных направлений");

        // ---- оценки ----
        assertEquals(200, client.rate(expertMath, a1, 5).getResponseCode());
        assertEquals(200, client.rate(expertMath, a2, 4).getResponseCode());
        assertEquals(200, client.rate(expertMath, a4, 3).getResponseCode());
        assertEquals(200, client.rate(expertPhysics, a2, 2).getResponseCode());
        assertEquals(200, client.rate(expertPhysics, a3, 5).getResponseCode());
        assertEquals(200, client.rate(expertBoth, a2, 4).getResponseCode());
        assertEquals(200, client.rate(expertBoth, a3, 4).getResponseCode());
        assertEquals(200, client.rate(expertBoth, a4, 5).getResponseCode());

        // эксперт не может оценивать заявки не по своим направлениям; участник не может оценивать вовсе
        client.assertError(client.rate(expertBoth, a5, 3), NOT_EXPERT_IN_DIRECTIONS);
        client.assertError(client.rate(expertBoth, a1, 3), NOT_EXPERT_IN_DIRECTIONS);
        client.assertError(client.rate(expertMath, a3, 3), NOT_EXPERT_IN_DIRECTIONS);
        client.assertError(client.rate(p1, a1, 3), "Эта операция доступна только эксперту");

        assertRated(expertMath, a1, 5, a2, 4, a4, 3);
        assertRated(expertPhysics, a2, 2, a3, 5);
        assertRated(expertBoth, a2, 4, a3, 4, a4, 5);

        // ---- изменения: смена оценки, удаление оценки, временная заявка ----
        assertEquals(200, client.rate(expertMath, a4, 5).getResponseCode());      // было 3
        assertEquals(200, client.removeRating(expertPhysics, a2).getResponseCode());

        int temporary = client.addApplication(p1, "Временная", 50, "математика");
        client.rate(expertMath, temporary, 5);
        assertEquals(200, client.cancel(p1, temporary).getResponseCode());
        client.assertError(client.cancel(p2, a1), "Нельзя отменить чужую заявку");

        assertRated(expertMath, a1, 5, a2, 4, a4, 5);
        assertRated(expertPhysics, a3, 5);
        assertEquals(Arrays.asList(a1, a2, a4),
                client.idsOf(client.applicationsOf(client.getApplications(expertMath))));

        // ---- участник 3 покидает сервер: его заявка исчезает ----
        assertEquals(200, server.leaveParticipant(p3).getResponseCode());
        client.assertError(client.addApplicationRaw(p3, "Поздняя", 10, "химия"), "Недействительный токен");

        // ---- эксперт по физике покидает сервер: его оценка заявки 3 исчезает ----
        assertEquals(200, server.leaveExpert(expertPhysics).getResponseCode());
        client.assertError(server.getRatedApplications(expertPhysics), "Недействительный токен");
        assertRated(expertBoth, a2, 4, a3, 4, a4, 5);

        // ---- итоговые средние: A1=5, A2=(4+4)/2=4, A3=4 (только оценка expertBoth), A4=(5+5)/2=5 ----
        // порядок: A4 (5; 400), A1 (5; 500), A3 (4; 200), A2 (4; 300)
        // фонд 1000: A4 -> остаток 600, A1 -> остаток 100, A3 и A2 не помещаются
        CompetitionResultDtoResponse result = client.resultOf(client.finish(p1, 1000, 3));
        assertEquals(Arrays.asList(a4, a1), client.grantedIds(result));
        assertEquals(100, result.getRemainingFund());
        assertEquals(5.0, result.getGrants().get(0).getAverageRating(), 0.0001);
        assertEquals("Криптография", result.getGrants().get(0).getTitle());
        assertEquals(400, result.getGrants().get(0).getAmount());

        // ---- после итогов ----
        client.assertError(client.addApplicationRaw(p2, "Новая", 10, "математика"), FINISHED_ERROR);
        client.assertError(client.rate(expertMath, a1, 1), FINISHED_ERROR);
        client.assertError(client.cancel(p1, a1), FINISHED_ERROR);
        client.assertError(client.finish(p2, 1000, 3), FINISHED_ERROR);

        CompetitionResultDtoResponse fetched = client.resultOf(server.getResults(expertBoth));
        assertEquals(client.grantedIds(result), client.grantedIds(fetched));
        assertEquals(result.getRemainingFund(), fetched.getRemainingFund());
    }

    /**
     * Сценарий с пачкой заявок, выходом и повторным входом, пропуском слишком дорогой заявки
     * и уходом участника перед подведением итогов.
     */
    @Test
    public void testBatchApplicationsAndRelogin() {
        Gson gson = new Gson();
        String participant = client.registerParticipantAndLogin("ivanov");
        String other = client.registerParticipantAndLogin("petrovich");
        String expert = client.registerExpertAndLogin("expert", "математика");

        // три заявки одним запросом
        ServerResponse added = server.addApplications(participant, gson.toJson(new AddApplicationsDtoRequest(Arrays.asList(
                new ApplicationDtoRequest("Малый", "Описание", Arrays.asList("математика"), 100),
                new ApplicationDtoRequest("Средний", "Описание", Arrays.asList("математика"), 200),
                new ApplicationDtoRequest("Большой", "Описание", Arrays.asList("математика"), 400)))));
        assertEquals(200, added.getResponseCode());
        List<Integer> ids = gson.fromJson(added.getResponseData(), AddApplicationsDtoResponse.class).getApplicationIds();
        assertEquals(3, ids.size());
        int small = ids.get(0);
        int medium = ids.get(1);
        int big = ids.get(2);

        // участник выходит и входит снова: старый токен недействителен, заявки на месте
        assertEquals(200, server.logout(participant).getResponseCode());
        client.assertError(client.addApplicationRaw(participant, "Ещё", 10, "математика"), "Недействительный токен");
        String newToken = client.loginAndGetToken("ivanov");
        assertNotEquals(participant, newToken);
        assertEquals(ids, client.idsOf(client.applicationsOf(client.getApplications(expert))));

        // заявка другого участника, которая исчезнет вместе с ним
        int foreign = client.addApplication(other, "Чужая", 50, "математика");
        assertEquals(4, client.applicationsOf(client.getApplications(expert)).size());
        client.rate(expert, foreign, 5);

        // оценки: Малый=3, Средний=5, Большой=4
        client.rate(expert, small, 3);
        client.rate(expert, medium, 5);
        client.rate(expert, big, 4);
        assertRated(expert, small, 3, medium, 5, big, 4, foreign, 5);

        // участник petrovich уходит вместе со своей заявкой и её оценкой
        assertEquals(200, server.leaveParticipant(other).getResponseCode());
        assertRated(expert, small, 3, medium, 5, big, 4);

        // порядок: Средний (5), Большой (4), Малый (3); фонд 500:
        // Средний -> остаток 300, Большой (400) не помещается, Малый -> остаток 200
        CompetitionResultDtoResponse result = client.resultOf(client.finish(newToken, 500, 0));
        assertEquals(Arrays.asList(medium, small), client.grantedIds(result));
        assertEquals(200, result.getRemainingFund());
    }

    /** Сервер начинает работу с чистого состояния: данные прошлого сервера не видны. */
    @Test
    public void testNewServerStartsEmpty() {
        String participant = client.registerParticipantAndLogin("ivanov");
        client.addApplication(participant, "Проект", 100, "математика");

        Server freshServer = new Server();
        ClientHelper freshClient = new ClientHelper(freshServer);
        freshClient.assertError(freshClient.login("ivanov"), "Неверный логин или пароль");
        assertEquals(200, freshClient.registerParticipant("ivanov").getResponseCode());
    }
}
