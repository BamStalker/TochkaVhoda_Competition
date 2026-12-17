package academy.tochkavhoda.competition.daoimpl;

import academy.tochkavhoda.competition.dao.UserDao;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.User;

public class UserDaoImpl implements UserDao {
    private final Database database = Database.getInstance();

    @Override
    public User getByLogin(String login) {
        return database.getUserByLogin(login);
    }

    @Override
    public User getById(int userId) throws ServerException {
        return database.getUserById(userId);
    }

    @Override
    public void login(int userId, String token) throws ServerException {
        database.addSession(token, userId);
    }

    @Override
    public void logout(String token) throws ServerException {
        database.logout(token);
    }

    @Override
    public User getUserByToken(String token) throws ServerException {
        return database.getUserByToken(token);
    }

    @Override
    public void delete(int userId) throws ServerException {
        database.removeUser(userId);
    }
}
