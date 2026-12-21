package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.CompetitionResult;

public interface CompetitionDao {
    boolean isFinished();

    void saveResult(CompetitionResult result);

    /** Возвращает итоги или выбрасывает исключение, если они ещё не подведены. */
    CompetitionResult getResult() throws ServerException;
}
