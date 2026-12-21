package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.dto.request.FinishCompetitionDtoRequest;
import academy.tochkavhoda.competition.dto.response.CompetitionResultDtoResponse;
import academy.tochkavhoda.competition.dto.response.GrantedApplicationDtoResponse;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.CompetitionResult;
import academy.tochkavhoda.competition.model.Grant;
import academy.tochkavhoda.competition.service.CompetitionService;
import academy.tochkavhoda.competition.service.UserService;

import java.util.ArrayList;
import java.util.List;

/** API-слой подведения итогов. Доступен любому вошедшему на сервер пользователю. */
class CompetitionApi {
    static final double MIN_THRESHOLD = 0;
    static final double MAX_THRESHOLD = 5;

    private final UserService userService = new UserService();
    private final CompetitionService competitionService = new CompetitionService();

    ServerResponse finishCompetition(String token, String requestJsonString) {
        try {
            ApiUtils.unwrap(userService.getUserId(token));
            FinishCompetitionDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, FinishCompetitionDtoRequest.class);
            if (request.getFund() <= 0) {
                throw new ServerException(ErrorCode.INVALID_FUND);
            }
            if (!(request.getThreshold() >= MIN_THRESHOLD && request.getThreshold() <= MAX_THRESHOLD)) {
                throw new ServerException(ErrorCode.INVALID_THRESHOLD);
            }
            CompetitionResult result =
                    ApiUtils.unwrap(competitionService.finish(request.getFund(), request.getThreshold()));
            return ApiUtils.ok(toDto(result));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse getResults(String token) {
        try {
            ApiUtils.unwrap(userService.getUserId(token));
            CompetitionResult result = ApiUtils.unwrap(competitionService.getResult());
            return ApiUtils.ok(toDto(result));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    private static CompetitionResultDtoResponse toDto(CompetitionResult result) {
        List<GrantedApplicationDtoResponse> grants = new ArrayList<>();
        for (Grant grant : result.getGrants()) {
            grants.add(new GrantedApplicationDtoResponse(grant.getApplication().getId(),
                    grant.getApplication().getTitle(), grant.getApplication().getParticipant().getFirmName(),
                    grant.getApplication().getAmount(), grant.getAverageRating()));
        }
        return new CompetitionResultDtoResponse(grants, result.getRemainingFund());
    }
}
