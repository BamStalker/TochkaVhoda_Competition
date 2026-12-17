package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.dto.request.AddApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.ApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.CancelApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.response.AddApplicationsDtoResponse;
import academy.tochkavhoda.competition.dto.response.EmptyDtoResponse;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.service.ApplicationService;
import academy.tochkavhoda.competition.service.UserService;

import java.util.ArrayList;
import java.util.List;

/**
 * API-слой для заявок. Порядок работы каждого метода:
 * 1) найти пользователя по токену и проверить полномочия;
 * 2) разобрать JSON в DTO;
 * 3) проверить данные запроса;
 * 4) вызвать бизнес-логику, передав только нужные значения (не DTO);
 * 5) собрать ответ.
 */
class ApplicationApi {
    private final UserService userService = new UserService();
    private final ApplicationService applicationService = new ApplicationService();

    ServerResponse addApplications(String token, String requestJsonString) {
        try {
            int participantId = ApiUtils.unwrap(userService.getParticipantId(token));
            AddApplicationsDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, AddApplicationsDtoRequest.class);
            validate(request);

            // все заявки уже проверены, поэтому либо сохраняются все, либо ни одна
            List<Integer> ids = new ArrayList<>();
            for (ApplicationDtoRequest item : request.getApplications()) {
                ids.add(ApiUtils.unwrap(applicationService.addApplication(participantId,
                        item.getTitle(), item.getDescription(), item.getDirections(), item.getAmount())));
            }
            return ApiUtils.ok(new AddApplicationsDtoResponse(ids));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse cancelApplication(String token, String requestJsonString) {
        try {
            int participantId = ApiUtils.unwrap(userService.getParticipantId(token));
            CancelApplicationDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, CancelApplicationDtoRequest.class);

            ApiUtils.unwrap(applicationService.cancelApplication(participantId, request.getApplicationId()));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    private static void validate(AddApplicationsDtoRequest request) throws ServerException {
        List<ApplicationDtoRequest> items = request.getApplications();
        if (items == null || items.isEmpty()) {
            throw new ServerException(ErrorCode.EMPTY_APPLICATIONS);
        }
        for (ApplicationDtoRequest item : items) {
            if (item == null) {
                throw new ServerException(ErrorCode.INVALID_JSON);
            }
            ApiUtils.validateNotBlank(item.getTitle(), ErrorCode.EMPTY_TITLE);
            ApiUtils.validateNotBlank(item.getDescription(), ErrorCode.EMPTY_DESCRIPTION);
            if (item.getDirections() == null || item.getDirections().isEmpty()
                    || item.getDirections().stream().anyMatch(ApiUtils::isBlank)) {
                throw new ServerException(ErrorCode.EMPTY_DIRECTIONS);
            }
            if (item.getAmount() <= 0) {
                throw new ServerException(ErrorCode.INVALID_AMOUNT);
            }
        }
    }
}
