package academy.tochkavhoda.competition.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import academy.tochkavhoda.competition.dto.response.ErrorDtoResponse;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.service.ResultService;

/** Вспомогательные методы слоя Server: разбор JSON, формирование ответов, проверки. */
final class ApiUtils {
    private static final Gson GSON = new Gson();

    private ApiUtils() {
    }

    static <T> T fromJson(String json, Class<T> clazz) throws ServerException {
        if (json == null || json.trim().isEmpty()) {
            throw new ServerException(ErrorCode.INVALID_JSON);
        }
        T result;
        try {
            result = GSON.fromJson(json, clazz);
        } catch (JsonSyntaxException e) {
            throw new ServerException(ErrorCode.INVALID_JSON);
        }
        if (result == null) {
            throw new ServerException(ErrorCode.INVALID_JSON);
        }
        return result;
    }

    static ServerResponse ok(Object responseDto) {
        return new ServerResponse(200, GSON.toJson(responseDto));
    }

    static ServerResponse error(ServerException e) {
        return new ServerResponse(400, GSON.toJson(new ErrorDtoResponse(e.getMessage())));
    }

    /** Возвращает данные успешного результата сервиса либо выбрасывает его ошибку. */
    static <T> T unwrap(ResultService<T> result) throws ServerException {
        if (!result.getIsSuccess()) {
            throw result.getServerException();
        }
        return result.getData();
    }

    static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    static void validateNotBlank(String value, ErrorCode errorCode) throws ServerException {
        if (isBlank(value)) {
            throw new ServerException(errorCode);
        }
    }
}
