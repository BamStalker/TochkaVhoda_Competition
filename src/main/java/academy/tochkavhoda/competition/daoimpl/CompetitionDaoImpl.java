package academy.tochkavhoda.competition.daoimpl;

import academy.tochkavhoda.competition.dao.CompetitionDao;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.CompetitionResult;

public class CompetitionDaoImpl implements CompetitionDao {
    private final Database database = Database.getInstance();

    @Override
    public boolean isFinished() {
        return database.isCompetitionFinished();
    }

    @Override
    public void saveResult(CompetitionResult result) {
        database.saveCompetitionResult(result);
    }

    @Override
    public CompetitionResult getResult() throws ServerException {
        return database.getCompetitionResult();
    }
}
