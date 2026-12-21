package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ApplicationDao;
import academy.tochkavhoda.competition.dao.CompetitionDao;
import academy.tochkavhoda.competition.dao.RatingDao;
import academy.tochkavhoda.competition.dao.UserDao;
import academy.tochkavhoda.competition.daoimpl.ApplicationDaoImpl;
import academy.tochkavhoda.competition.daoimpl.CompetitionDaoImpl;
import academy.tochkavhoda.competition.daoimpl.RatingDaoImpl;
import academy.tochkavhoda.competition.daoimpl.UserDaoImpl;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Expert;
import academy.tochkavhoda.competition.model.Rating;
import academy.tochkavhoda.competition.model.User;

import java.util.List;

/** Бизнес-логика оценок. Данные приходят уже проверенными слоем Server. */
public class RatingService {
    private final UserDao userDao = new UserDaoImpl();
    private final ApplicationDao applicationDao = new ApplicationDaoImpl();
    private final RatingDao ratingDao = new RatingDaoImpl();
    private final CompetitionDao competitionDao = new CompetitionDaoImpl();

    /** Ставит оценку заявке. Если эксперт уже оценивал её, оценка изменяется. */
    public ResultService<Void> rate(int expertId, int applicationId, int value) {
        try {
            checkNotFinished();
            Expert expert = getExpert(expertId);
            Application application = applicationDao.getById(applicationId);
            if (!DirectionUtils.intersects(expert.getDirections(), application.getDirections())) {
                throw new ServerException(ErrorCode.DIRECTION_MISMATCH);
            }
            ratingDao.save(new Rating(application, expert, value));
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }

    public ResultService<Void> removeRating(int expertId, int applicationId) {
        try {
            checkNotFinished();
            getExpert(expertId);
            ratingDao.delete(applicationId, expertId);
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }

    /** Все оценки этого эксперта (вместе с заявками). */
    public ResultService<List<Rating>> getRatingsOfExpert(int expertId) {
        try {
            getExpert(expertId);
            return ResultService.success(ratingDao.getByExpert(expertId));
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    private void checkNotFinished() throws ServerException {
        if (competitionDao.isFinished()) {
            throw new ServerException(ErrorCode.COMPETITION_FINISHED);
        }
    }

    private Expert getExpert(int expertId) throws ServerException {
        User user = userDao.getById(expertId);
        if (!(user instanceof Expert)) {
            throw new ServerException(ErrorCode.NOT_EXPERT);
        }
        return (Expert) user;
    }
}
