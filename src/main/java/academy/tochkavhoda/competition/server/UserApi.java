package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.dto.request.LoginDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterExpertDtoRequest;
import academy.tochkavhoda.competition.dto.request.RegisterParticipantDtoRequest;
import academy.tochkavhoda.competition.dto.response.EmptyDtoResponse;
import academy.tochkavhoda.competition.dto.response.LoginDtoResponse;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.service.ExpertService;
import academy.tochkavhoda.competition.service.ParticipantService;
import academy.tochkavhoda.competition.service.UserService;

/** API-слой для пользователей: регистрация, вход, выход, выход с сервера (leave). */
class UserApi {
    private final UserService userService = new UserService();
    private final ParticipantService participantService = new ParticipantService();
    private final ExpertService expertService = new ExpertService();

    ServerResponse registerParticipant(String requestJsonString) {
        try {
            RegisterParticipantDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, RegisterParticipantDtoRequest.class);
            ApiUtils.validateNotBlank(request.getFirstName(), ErrorCode.EMPTY_FIRST_NAME);
            ApiUtils.validateNotBlank(request.getLastName(), ErrorCode.EMPTY_LAST_NAME);
            ApiUtils.validateNotBlank(request.getFirmName(), ErrorCode.EMPTY_FIRM_NAME);
            ApiUtils.validateLogin(request.getLogin());
            ApiUtils.validatePassword(request.getPassword());

            ApiUtils.unwrap(participantService.register(request.getFirstName(), request.getLastName(),
                    request.getFirmName(), request.getLogin(), request.getPassword()));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse registerExpert(String requestJsonString) {
        try {
            RegisterExpertDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, RegisterExpertDtoRequest.class);
            ApiUtils.validateNotBlank(request.getFirstName(), ErrorCode.EMPTY_FIRST_NAME);
            ApiUtils.validateNotBlank(request.getLastName(), ErrorCode.EMPTY_LAST_NAME);
            if (request.getDirections() == null || request.getDirections().isEmpty()
                    || request.getDirections().stream().anyMatch(ApiUtils::isBlank)) {
                throw new ServerException(ErrorCode.EMPTY_DIRECTIONS);
            }
            ApiUtils.validateLogin(request.getLogin());
            ApiUtils.validatePassword(request.getPassword());

            ApiUtils.unwrap(expertService.register(request.getFirstName(), request.getLastName(),
                    request.getDirections(), request.getLogin(), request.getPassword()));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse login(String requestJsonString) {
        try {
            LoginDtoRequest request = ApiUtils.fromJson(requestJsonString, LoginDtoRequest.class);
            ApiUtils.validateNotBlank(request.getLogin(), ErrorCode.EMPTY_LOGIN);
            ApiUtils.validateNotBlank(request.getPassword(), ErrorCode.EMPTY_PASSWORD);

            String token = ApiUtils.unwrap(userService.login(request.getLogin(), request.getPassword()));
            return ApiUtils.ok(new LoginDtoResponse(token));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse logout(String token) {
        try {
            ApiUtils.unwrap(userService.logout(token));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse leaveParticipant(String token) {
        try {
            int participantId = ApiUtils.unwrap(userService.getParticipantId(token));
            ApiUtils.unwrap(participantService.leave(participantId));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse leaveExpert(String token) {
        try {
            int expertId = ApiUtils.unwrap(userService.getExpertId(token));
            ApiUtils.unwrap(expertService.leave(expertId));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }
}
