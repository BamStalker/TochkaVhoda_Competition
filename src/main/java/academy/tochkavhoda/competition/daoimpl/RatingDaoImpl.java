package academy.tochkavhoda.competition.daoimpl;

import academy.tochkavhoda.competition.dao.RatingDao;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Rating;

import java.util.List;

public class RatingDaoImpl implements RatingDao {
    private final Database database = Database.getInstance();

    @Override
    public void save(Rating rating) {
        database.saveRating(rating);
    }

    @Override
    public void delete(int applicationId, int expertId) throws ServerException {
        database.deleteRating(applicationId, expertId);
    }

    @Override
    public void deleteByApplication(int applicationId) {
        database.deleteRatingsByApplication(applicationId);
    }

    @Override
    public void deleteByExpert(int expertId) {
        database.deleteRatingsByExpert(expertId);
    }

    @Override
    public List<Rating> getByExpert(int expertId) {
        return database.getRatingsByExpert(expertId);
    }

    @Override
    public List<Rating> getByApplication(int applicationId) {
        return database.getRatingsByApplication(applicationId);
    }
}
