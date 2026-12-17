package academy.tochkavhoda.competition.server;

import academy.tochkavhoda.competition.dto.request.GetApplicationsDtoRequest;
import academy.tochkavhoda.competition.dto.request.RateApplicationDtoRequest;
import academy.tochkavhoda.competition.dto.request.RemoveRatingDtoRequest;
import academy.tochkavhoda.competition.dto.response.ApplicationDtoResponse;
import academy.tochkavhoda.competition.dto.response.EmptyDtoResponse;
import academy.tochkavhoda.competition.dto.response.GetApplicationsDtoResponse;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Rating;
import academy.tochkavhoda.competition.service.ApplicationService;
import academy.tochkavhoda.competition.service.RatingService;
import academy.tochkavhoda.competition.service.UserService;

import java.util.ArrayList;
import java.util.List;

/** API-слой для операций эксперта: оценки и списки заявок. */
class ExpertApi {
    static final int MIN_RATING = 1;
    static final int MAX_RATING = 5;

    private final UserService userService = new UserService();
    private final RatingService ratingService = new RatingService();
    private final ApplicationService applicationService = new ApplicationService();

    ServerResponse rateApplication(String token, String requestJsonString) {
        try {
            int expertId = ApiUtils.unwrap(userService.getExpertId(token));
            RateApplicationDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, RateApplicationDtoRequest.class);
            if (request.getRating() < MIN_RATING || request.getRating() > MAX_RATING) {
                throw new ServerException(ErrorCode.INVALID_RATING);
            }
            ApiUtils.unwrap(ratingService.rate(expertId, request.getApplicationId(), request.getRating()));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse removeRating(String token, String requestJsonString) {
        try {
            int expertId = ApiUtils.unwrap(userService.getExpertId(token));
            RemoveRatingDtoRequest request =
                    ApiUtils.fromJson(requestJsonString, RemoveRatingDtoRequest.class);
            ApiUtils.unwrap(ratingService.removeRating(expertId, request.getApplicationId()));
            return ApiUtils.ok(new EmptyDtoResponse());
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    /** requestJsonString можно не передавать (null или пустая строка): тогда берутся все направления эксперта. */
    ServerResponse getApplications(String token, String requestJsonString) {
        try {
            int expertId = ApiUtils.unwrap(userService.getExpertId(token));
            List<String> directions = new ArrayList<>();
            if (!ApiUtils.isBlank(requestJsonString)) {
                GetApplicationsDtoRequest request =
                        ApiUtils.fromJson(requestJsonString, GetApplicationsDtoRequest.class);
                if (request.getDirections() != null) {
                    if (request.getDirections().stream().anyMatch(ApiUtils::isBlank)) {
                        throw new ServerException(ErrorCode.EMPTY_DIRECTIONS);
                    }
                    directions = request.getDirections();
                }
            }
            List<Application> applications =
                    ApiUtils.unwrap(applicationService.getApplicationsForExpert(expertId, directions));
            List<ApplicationDtoResponse> items = new ArrayList<>();
            for (Application application : applications) {
                items.add(toDto(application, null));
            }
            return ApiUtils.ok(new GetApplicationsDtoResponse(items));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    ServerResponse getRatedApplications(String token) {
        try {
            int expertId = ApiUtils.unwrap(userService.getExpertId(token));
            List<Rating> ratings = ApiUtils.unwrap(ratingService.getRatingsOfExpert(expertId));
            List<ApplicationDtoResponse> items = new ArrayList<>();
            for (Rating rating : ratings) {
                items.add(toDto(rating.getApplication(), rating.getValue()));
            }
            return ApiUtils.ok(new GetApplicationsDtoResponse(items));
        } catch (ServerException e) {
            return ApiUtils.error(e);
        }
    }

    private static ApplicationDtoResponse toDto(Application application, Integer rating) {
        return new ApplicationDtoResponse(application.getId(), application.getTitle(),
                application.getDescription(), new ArrayList<>(application.getDirections()),
                application.getAmount(), application.getParticipant().getFirmName(), rating);
    }
}
