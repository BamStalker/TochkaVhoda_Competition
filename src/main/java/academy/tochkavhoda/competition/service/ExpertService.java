package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ExpertDao;
import academy.tochkavhoda.competition.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Expert;

import java.util.ArrayList;
import java.util.List;

/** Бизнес-логика экспертов. */
public class ExpertService {
    private final ExpertDao expertDao = new ExpertDaoImpl();

    public ResultService<Void> register(String firstName, String lastName, List<String> directions,
                                        String login, String password) {
        try {
            expertDao.insert(new Expert(firstName, lastName, new ArrayList<>(directions), login, password));
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }
}
