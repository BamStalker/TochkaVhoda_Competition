package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ApplicationDao;
import academy.tochkavhoda.competition.dao.ParticipantDao;
import academy.tochkavhoda.competition.dao.RatingDao;
import academy.tochkavhoda.competition.dao.UserDao;
import academy.tochkavhoda.competition.daoimpl.ApplicationDaoImpl;
import academy.tochkavhoda.competition.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.daoimpl.RatingDaoImpl;
import academy.tochkavhoda.competition.daoimpl.UserDaoImpl;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Participant;

/** Бизнес-логика участников: регистрация и выход с сервера. */
public class ParticipantService {
    private final ParticipantDao participantDao = new ParticipantDaoImpl();
    private final UserDao userDao = new UserDaoImpl();
    private final ApplicationDao applicationDao = new ApplicationDaoImpl();
    private final RatingDao ratingDao = new RatingDaoImpl();

    public ResultService<Void> register(String firstName, String lastName, String firmName,
                                        String login, String password) {
        try {
            participantDao.insert(new Participant(firstName, lastName, firmName, login, password));
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }

    /** Участник покидает сервер: удаляются он сам, его сессии, все его заявки и оценки этих заявок. */
    public ResultService<Void> leave(int participantId) {
        try {
            for (Application application : applicationDao.getByParticipant(participantId)) {
                ratingDao.deleteByApplication(application.getId());
                applicationDao.delete(application.getId());
            }
            userDao.delete(participantId);
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }
}
