package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ExpertDao;
import academy.tochkavhoda.competition.dao.RatingDao;
import academy.tochkavhoda.competition.dao.UserDao;
import academy.tochkavhoda.competition.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.daoimpl.RatingDaoImpl;
import academy.tochkavhoda.competition.daoimpl.UserDaoImpl;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Expert;

import java.util.ArrayList;
import java.util.List;

/** Бизнес-логика экспертов: регистрация и выход с сервера. */
public class ExpertService {
    private final ExpertDao expertDao = new ExpertDaoImpl();
    private final UserDao userDao = new UserDaoImpl();
    private final RatingDao ratingDao = new RatingDaoImpl();

    public ResultService<Void> register(String firstName, String lastName, List<String> directions,
                                        String login, String password) {
        try {
            expertDao.insert(new Expert(firstName, lastName, new ArrayList<>(directions), login, password));
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }

    /** Эксперт покидает сервер: удаляются он сам, его сессии и все его оценки. */
    public ResultService<Void> leave(int expertId) {
        try {
            ratingDao.deleteByExpert(expertId);
            userDao.delete(expertId);
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }
}
