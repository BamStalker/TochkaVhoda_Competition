package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Rating;

import java.util.List;

public interface RatingDao {
    /** Сохраняет оценку (новую или вместо прежней оценки этого эксперта). */
    void save(Rating rating);

    void delete(int applicationId, int expertId) throws ServerException;

    void deleteByApplication(int applicationId);

    void deleteByExpert(int expertId);

    List<Rating> getByExpert(int expertId);

    List<Rating> getByApplication(int applicationId);
}
