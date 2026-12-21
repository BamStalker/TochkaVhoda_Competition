package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.UserDao;
import academy.tochkavhoda.competition.daoimpl.UserDaoImpl;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Expert;
import academy.tochkavhoda.competition.model.Participant;
import academy.tochkavhoda.competition.model.User;

import java.util.UUID;

/** Вход, выход и определение пользователя по токену. */
public class UserService {
    private final UserDao userDao = new UserDaoImpl();

    /** Проверяет логин и пароль и открывает сессию. Возвращает токен. */
    public ResultService<String> login(String login, String password) {
        try {
            User user = userDao.getByLogin(login);
            if (user == null || !user.getPassword().equals(password)) {
                throw new ServerException(ErrorCode.INVALID_LOGIN_OR_PASSWORD);
            }
            String token = UUID.randomUUID().toString();
            userDao.login(user.getId(), token);
            return ResultService.success(token);
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    public ResultService<Void> logout(String token) {
        try {
            userDao.logout(token);
            return new ResultService<>(true);
        } catch (ServerException e) {
            return new ResultService<>(false, e);
        }
    }

    /** Находит по токену любого пользователя. Возвращает его id. */
    public ResultService<Integer> getUserId(String token) {
        try {
            return ResultService.success(userDao.getUserByToken(token).getId());
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    /** Находит по токену пользователя и проверяет, что это участник. Возвращает id участника. */
    public ResultService<Integer> getParticipantId(String token) {
        try {
            User user = userDao.getUserByToken(token);
            if (!(user instanceof Participant)) {
                throw new ServerException(ErrorCode.NOT_PARTICIPANT);
            }
            return ResultService.success(user.getId());
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    /** Находит по токену пользователя и проверяет, что это эксперт. Возвращает id эксперта. */
    public ResultService<Integer> getExpertId(String token) {
        try {
            User user = userDao.getUserByToken(token);
            if (!(user instanceof Expert)) {
                throw new ServerException(ErrorCode.NOT_EXPERT);
            }
            return ResultService.success(user.getId());
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }
}
