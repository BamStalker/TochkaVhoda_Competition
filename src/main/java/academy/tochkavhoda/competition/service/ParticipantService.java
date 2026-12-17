package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ParticipantDao;
import academy.tochkavhoda.competition.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Participant;

/** Бизнес-логика участников. */
public class ParticipantService {
    private final ParticipantDao participantDao = new ParticipantDaoImpl();

    public ResultService<Void> register(String firstName, String lastName, String firmName,
                                        String login, String password) {
        try {
            participantDao.insert(new Participant(firstName, lastName, firmName, login, password));
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }
}
