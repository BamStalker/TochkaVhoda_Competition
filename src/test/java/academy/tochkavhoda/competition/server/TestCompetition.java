package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.dto.response.CompetitionResultDtoResponse;
import academy.tochkavhoda.competition.dto.response.GrantedApplicationDtoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestCompetition {
    private static final String FINISHED_ERROR = "Итоги уже подведены: приём заявок и оценок прекращён";

    private Server server;
    private ClientHelper client;
    private String participantToken;
    private String firstExpertToken;
    private String secondExpertToken;

    @BeforeEach
    public void setUp() {
        server = new Server();
        client = new ClientHelper(server);
        participantToken = client.registerParticipantAndLogin("ivanov");
        firstExpertToken = client.registerExpertAndLogin("petrov", "математика");
        secondExpertToken = client.registerExpertAndLogin("sidorov", "математика");
    }

    /** Создаёт заявку и сразу ставит ей оценку первым экспертом (rating = 0 означает "не оценивать"). */
    private int application(String title, int amount, int rating) {
        int id = client.addApplication(participantToken, title, amount, "математика");
        if (rating > 0) {
            assertEquals(200, client.rate(firstExpertToken, id, rating).getResponseCode());
        }
        return id;
    }

    // ---------- ранжирование и раздача фонда ----------

    @Test
    public void testRankingByAverageAndFund() {
        int a1 = application("A1", 100, 5);
        int a2 = application("A2", 200, 4);
        application("A3", 50, 3);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 300, 0));
        assertEquals(Arrays.asList(a1, a2), client.grantedIds(result));
        assertEquals(0, result.getRemainingFund());
    }

    @Test
    public void testOrderDoesNotDependOnCreationOrder() {
        int low = application("Низкая оценка", 10, 2);
        int high = application("Высокая оценка", 10, 5);
        int middle = application("Средняя оценка", 10, 3);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Arrays.asList(high, middle, low), client.grantedIds(result));
    }

    @Test
    public void testSkipsTooExpensiveApplicationAndContinues() {
        int a1 = application("A1", 100, 5);
        application("A2", 200, 4);
        int a3 = application("A3", 50, 3);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 250, 0));
        // A2 не помещается в остаток 150 и пропускается, A3 помещается
        assertEquals(Arrays.asList(a1, a3), client.grantedIds(result));
        assertEquals(100, result.getRemainingFund());
    }

    @Test
    public void testApplicationEqualToRemainingFundIsGranted() {
        int a1 = application("A1", 100, 5);
        int a2 = application("A2", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 200, 0));
        assertEquals(Arrays.asList(a1, a2), client.grantedIds(result));
        assertEquals(0, result.getRemainingFund());
    }

    @Test
    public void testApplicationLargerThanWholeFundIsSkipped() {
        application("Слишком дорогая", 5000, 5);
        int cheap = application("Дешёвая", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Collections.singletonList(cheap), client.grantedIds(result));
        assertEquals(900, result.getRemainingFund());
    }

    @Test
    public void testEqualAverageSortedByAmountAscending() {
        application("Дорогая", 300, 4);
        int cheap = application("Дешёвая", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 350, 0));
        // сначала дешёвая (остаток 250), дорогая уже не помещается
        assertEquals(Collections.singletonList(cheap), client.grantedIds(result));
        assertEquals(250, result.getRemainingFund());
    }

    @Test
    public void testEqualAverageBothGrantedInOrderOfAmount() {
        int expensive = application("Дорогая", 300, 4);
        int cheap = application("Дешёвая", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Arrays.asList(cheap, expensive), client.grantedIds(result));
    }

    @Test
    public void testEqualAverageAndAmountExactlyOneGranted() {
        int first = application("Первая", 100, 4);
        int second = application("Вторая", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 100, 0));
        assertEquals(1, result.getGrants().size());
        assertTrue(Arrays.asList(first, second).contains(result.getGrants().get(0).getApplicationId()));
        assertEquals(0, result.getRemainingFund());
    }

    @Test
    public void testEqualAverageAndAmountBothGrantedWhenFundIsEnough() {
        int first = application("Первая", 100, 4);
        int second = application("Вторая", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(2, result.getGrants().size());
        assertTrue(client.grantedIds(result).containsAll(Arrays.asList(first, second)));
        assertEquals(800, result.getRemainingFund());
    }

    // ---------- пороговая оценка ----------

    @Test
    public void testThresholdStopsDistribution() {
        int a = application("A", 100, 5);
        application("B", 100, 3);
        application("C", 100, 2);

        // оценка 3 не больше порога 3, поэтому распределение заканчивается, остаток не распределяется
        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 3));
        assertEquals(Collections.singletonList(a), client.grantedIds(result));
        assertEquals(900, result.getRemainingFund());
    }

    @Test
    public void testApplicationAboveThresholdIsGranted() {
        int a = application("A", 100, 4);
        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 3.5));
        assertEquals(Collections.singletonList(a), client.grantedIds(result));
    }

    @Test
    public void testThresholdFiveGrantsNothing() {
        application("A", 100, 5);
        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 5));
        assertTrue(result.getGrants().isEmpty());
        assertEquals(1000, result.getRemainingFund());
    }

    @Test
    public void testUnratedApplicationGetsNoGrant() {
        int rated = application("Оценённая", 100, 1);
        application("Без оценок", 10, 0);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Collections.singletonList(rated), client.grantedIds(result));
        assertEquals(900, result.getRemainingFund());
    }

    // ---------- средняя оценка ----------

    @Test
    public void testAverageOfSeveralExperts() {
        int a = application("A", 100, 5);
        client.rate(secondExpertToken, a, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(4.5, result.getGrants().get(0).getAverageRating(), 0.0001);
    }

    @Test
    public void testAverageDecidesNotSingleHighRating() {
        // у A оценки 5 и 1 (среднее 3), у B одна оценка 4: B выше
        int a = application("A", 100, 5);
        client.rate(secondExpertToken, a, 1);
        int b = application("B", 100, 4);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Arrays.asList(b, a), client.grantedIds(result));
    }

    @Test
    public void testRemovedRatingIsNotCounted() {
        int a = application("A", 100, 5);
        client.removeRating(firstExpertToken, a);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertTrue(result.getGrants().isEmpty());
    }

    @Test
    public void testChangedRatingIsCounted() {
        int a = application("A", 100, 1);
        client.rate(firstExpertToken, a, 5);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(5.0, result.getGrants().get(0).getAverageRating(), 0.0001);
    }

    @Test
    public void testCancelledApplicationIsNotInResults() {
        int cancelled = application("Отменённая", 100, 5);
        int kept = application("Оставленная", 100, 4);
        client.cancel(participantToken, cancelled);

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(Collections.singletonList(kept), client.grantedIds(result));
    }

    @Test
    public void testRatingsOfExpertWhoLeftAreNotCounted() {
        int a = application("A", 100, 1);
        client.rate(secondExpertToken, a, 5);
        server.leaveExpert(firstExpertToken); // оценка 1 исчезает, остаётся только 5

        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 1000, 0));
        assertEquals(5.0, result.getGrants().get(0).getAverageRating(), 0.0001);
    }

    // ---------- содержимое результата ----------

    @Test
    public void testResultContainsApplicationDetails() {
        int a = application("Проект А", 1234, 5);

        GrantedApplicationDtoResponse grant =
                client.resultOf(client.finish(participantToken, 5000, 0)).getGrants().get(0);
        assertEquals(a, grant.getApplicationId());
        assertEquals("Проект А", grant.getTitle());
        assertEquals("ООО Ромашка", grant.getFirmName());
        assertEquals(1234, grant.getAmount());
        assertEquals(5.0, grant.getAverageRating(), 0.0001);
    }

    @Test
    public void testNoApplicationsAtAll() {
        CompetitionResultDtoResponse result = client.resultOf(client.finish(participantToken, 500, 0));
        assertTrue(result.getGrants().isEmpty());
        assertEquals(500, result.getRemainingFund());
    }

    // ---------- кто может подводить итоги ----------

    @Test
    public void testFinishByExpertIsAllowed() {
        application("A", 100, 5);
        assertEquals(200, client.finish(firstExpertToken, 1000, 0).getResponseCode());
    }

    // ---------- после подведения итогов ----------

    @Test
    public void testNewApplicationsRejectedAfterFinish() {
        client.finish(participantToken, 1000, 0);
        client.assertError(client.addApplicationRaw(participantToken, "Поздняя", 100, "математика"), FINISHED_ERROR);
    }

    @Test
    public void testRatingsRejectedAfterFinish() {
        int a = application("A", 100, 3);
        client.finish(participantToken, 1000, 0);

        client.assertError(client.rate(firstExpertToken, a, 5), FINISHED_ERROR);
        client.assertError(client.removeRating(firstExpertToken, a), FINISHED_ERROR);
    }

    @Test
    public void testCancelRejectedAfterFinish() {
        int a = application("A", 100, 3);
        client.finish(participantToken, 1000, 0);
        client.assertError(client.cancel(participantToken, a), FINISHED_ERROR);
    }

    @Test
    public void testFinishTwiceRejected() {
        client.finish(participantToken, 1000, 0);
        client.assertError(client.finish(participantToken, 1000, 0), FINISHED_ERROR);
    }

    @Test
    public void testListsStillWorkAfterFinish() {
        int a = application("A", 100, 3);
        client.finish(participantToken, 1000, 0);

        assertEquals(Collections.singletonList(a),
                client.idsOf(client.applicationsOf(client.getApplications(firstExpertToken))));
        assertEquals(1, client.applicationsOf(server.getRatedApplications(firstExpertToken)).size());
    }

    // ---------- getResults ----------

    @Test
    public void testGetResultsEqualsFinishResult() {
        application("A", 100, 5);
        application("B", 100, 4);
        CompetitionResultDtoResponse finished = client.resultOf(client.finish(participantToken, 150, 0));

        CompetitionResultDtoResponse fetched = client.resultOf(server.getResults(secondExpertToken));
        assertEquals(client.grantedIds(finished), client.grantedIds(fetched));
        assertEquals(finished.getRemainingFund(), fetched.getRemainingFund());
    }

    @Test
    public void testGetResultsBeforeFinish() {
        client.assertError(server.getResults(participantToken), "Итоги ещё не подведены");
    }

    @Test
    public void testGetResultsInvalidToken() {
        client.finish(participantToken, 1000, 0);
        client.assertError(server.getResults("unknown-token"), "Недействительный токен");
        client.assertError(server.getResults(null), "Недействительный токен");
    }

    @Test
    public void testResultsAreSnapshotAfterParticipantLeaves() {
        application("A", 100, 5);
        List<Integer> before = client.grantedIds(client.resultOf(client.finish(participantToken, 1000, 0)));

        server.leaveParticipant(participantToken);

        assertEquals(before, client.grantedIds(client.resultOf(server.getResults(firstExpertToken))));
    }

    // ---------- некорректные запросы ----------

    @Test
    public void testFinishInvalidFund() {
        client.assertError(client.finish(participantToken, 0, 0), "Общий фонд должен быть больше нуля");
        client.assertError(client.finish(participantToken, -5, 0), "Общий фонд должен быть больше нуля");
        client.assertError(server.finishCompetition(participantToken, "{}"), "Общий фонд должен быть больше нуля");
    }

    @Test
    public void testFinishInvalidThreshold() {
        client.assertError(client.finish(participantToken, 1000, -1), "Пороговая оценка должна быть от 0 до 5");
        client.assertError(client.finish(participantToken, 1000, 5.5), "Пороговая оценка должна быть от 0 до 5");
    }

    @Test
    public void testFinishInvalidToken() {
        client.assertError(client.finish("unknown-token", 1000, 0), "Недействительный токен");
    }

    @Test
    public void testFinishInvalidJson() {
        client.assertError(server.finishCompetition(participantToken, "не json"), "Некорректный формат запроса");
        client.assertError(server.finishCompetition(participantToken, null), "Некорректный формат запроса");
    }

    @Test
    public void testFailedFinishDoesNotCloseCompetition() {
        client.finish(participantToken, 0, 0); // ошибка: фонд 0
        assertEquals(200, client.addApplicationRaw(participantToken, "Проект", 100, "математика").getResponseCode());
        client.assertError(server.getResults(participantToken), "Итоги ещё не подведены");
    }
}
