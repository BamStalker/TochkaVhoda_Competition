package academy.tochkavhoda.competition.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class TestLeave {
    private Server server;
    private ClientHelper client;
    private String participantToken;
    private String expertToken;
    private String secondExpertToken;

    @BeforeEach
    public void setUp() {
        server = new Server();
        client = new ClientHelper(server);
        participantToken = client.registerParticipantAndLogin("ivanov");
        expertToken = client.registerExpertAndLogin("petrov", "математика");
        secondExpertToken = client.registerExpertAndLogin("sidorov", "математика");
    }

    // ---------- участник ----------

    @Test
    public void testLeaveParticipant() {
        ServerResponse response = server.leaveParticipant(participantToken);
        assertEquals(200, response.getResponseCode());
        assertEquals("{}", response.getResponseData());
    }

    @Test
    public void testParticipantTokenInvalidAfterLeave() {
        server.leaveParticipant(participantToken);
        client.assertError(client.addApplicationRaw(participantToken, "Проект", 100, "математика"),
                "Недействительный токен");
        client.assertError(server.logout(participantToken), "Недействительный токен");
    }

    @Test
    public void testParticipantCannotLoginAfterLeave() {
        server.leaveParticipant(participantToken);
        client.assertError(client.login("ivanov"), "Неверный логин или пароль");
    }

    @Test
    public void testParticipantLoginCanBeReusedAfterLeave() {
        server.leaveParticipant(participantToken);
        assertEquals(200, client.registerParticipant("ivanov").getResponseCode());
        assertNotNull(client.loginAndGetToken("ivanov"));
    }

    @Test
    public void testLeaveParticipantRemovesHisApplicationsAndTheirRatings() {
        int applicationId = client.addApplication(participantToken, "Проект", 100, "математика");
        client.rate(expertToken, applicationId, 5);

        server.leaveParticipant(participantToken);

        assertTrue(client.applicationsOf(client.getApplications(expertToken)).isEmpty());
        assertTrue(client.applicationsOf(client.getApplications(secondExpertToken)).isEmpty());
        assertTrue(client.applicationsOf(server.getRatedApplications(expertToken)).isEmpty());
        client.assertError(client.rate(secondExpertToken, applicationId, 3), "Заявка не найдена");
    }

    @Test
    public void testLeaveParticipantDoesNotAffectOthers() {
        String otherParticipantToken = client.registerParticipantAndLogin("kuznetsov");
        client.addApplication(participantToken, "Проект первого", 100, "математика");
        int otherId = client.addApplication(otherParticipantToken, "Проект второго", 200, "математика");

        server.leaveParticipant(participantToken);

        assertEquals(Collections.singletonList(otherId),
                client.idsOf(client.applicationsOf(client.getApplications(expertToken))));
        // другой участник продолжает работать
        assertEquals(200, client.cancel(otherParticipantToken, otherId).getResponseCode());
    }

    @Test
    public void testLeaveParticipantWithoutApplications() {
        assertEquals(200, server.leaveParticipant(participantToken).getResponseCode());
    }

    @Test
    public void testLeaveParticipantByExpert() {
        client.assertError(server.leaveParticipant(expertToken), "Эта операция доступна только участнику");
        // эксперт остался на сервере
        assertEquals(200, server.logout(expertToken).getResponseCode());
    }

    @Test
    public void testLeaveParticipantInvalidToken() {
        client.assertError(server.leaveParticipant("unknown-token"), "Недействительный токен");
        client.assertError(server.leaveParticipant(null), "Недействительный токен");
    }

    @Test
    public void testLeaveParticipantTwice() {
        server.leaveParticipant(participantToken);
        client.assertError(server.leaveParticipant(participantToken), "Недействительный токен");
    }

    @Test
    public void testLeaveParticipantAfterLogoutAndLoginAgain() {
        server.logout(participantToken);
        String newToken = client.loginAndGetToken("ivanov");
        assertEquals(200, server.leaveParticipant(newToken).getResponseCode());
    }

    // ---------- эксперт ----------

    @Test
    public void testLeaveExpert() {
        ServerResponse response = server.leaveExpert(expertToken);
        assertEquals(200, response.getResponseCode());
        assertEquals("{}", response.getResponseData());
    }

    @Test
    public void testExpertTokenInvalidAfterLeave() {
        server.leaveExpert(expertToken);
        client.assertError(server.getRatedApplications(expertToken), "Недействительный токен");
        client.assertError(server.logout(expertToken), "Недействительный токен");
    }

    @Test
    public void testExpertCannotLoginAfterLeave() {
        server.leaveExpert(expertToken);
        client.assertError(client.login("petrov"), "Неверный логин или пароль");
    }

    @Test
    public void testExpertLoginCanBeReusedAfterLeave() {
        server.leaveExpert(expertToken);
        assertEquals(200, client.registerExpert("petrov", "физика").getResponseCode());
        assertNotNull(client.loginAndGetToken("petrov"));
    }

    @Test
    public void testLeaveExpertRemovesHisRatingsOnly() {
        int applicationId = client.addApplication(participantToken, "Проект", 100, "математика");
        client.rate(expertToken, applicationId, 5);
        client.rate(secondExpertToken, applicationId, 3);

        server.leaveExpert(expertToken);

        // оценка второго эксперта осталась, заявка осталась
        assertEquals(1, client.applicationsOf(server.getRatedApplications(secondExpertToken)).size());
        assertEquals(3, client.applicationsOf(server.getRatedApplications(secondExpertToken))
                .get(0).getRating().intValue());
        assertEquals(Collections.singletonList(applicationId),
                client.idsOf(client.applicationsOf(client.getApplications(secondExpertToken))));
    }

    @Test
    public void testLeaveExpertDoesNotRemoveApplications() {
        int applicationId = client.addApplication(participantToken, "Проект", 100, "математика");
        client.rate(expertToken, applicationId, 5);
        server.leaveExpert(expertToken);
        assertEquals(200, client.cancel(participantToken, applicationId).getResponseCode());
    }

    @Test
    public void testLeaveExpertByParticipant() {
        client.assertError(server.leaveExpert(participantToken), "Эта операция доступна только эксперту");
        assertEquals(200, server.logout(participantToken).getResponseCode());
    }

    @Test
    public void testLeaveExpertInvalidToken() {
        client.assertError(server.leaveExpert("unknown-token"), "Недействительный токен");
        client.assertError(server.leaveExpert(null), "Недействительный токен");
    }

    @Test
    public void testLeaveExpertTwice() {
        server.leaveExpert(expertToken);
        client.assertError(server.leaveExpert(expertToken), "Недействительный токен");
    }

    @Test
    public void testLoginIsFreeForOtherRoleAfterLeave() {
        // логин участника после выхода можно занять экспертом
        server.leaveParticipant(participantToken);
        assertEquals(200, client.registerExpert("ivanov", "математика").getResponseCode());
        assertNotNull(client.loginAndGetToken("ivanov"));
    }
}
