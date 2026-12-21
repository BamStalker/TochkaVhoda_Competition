package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.dao.ApplicationDao;
import academy.tochkavhoda.competition.dao.CompetitionDao;
import academy.tochkavhoda.competition.dao.RatingDao;
import academy.tochkavhoda.competition.daoimpl.ApplicationDaoImpl;
import academy.tochkavhoda.competition.daoimpl.CompetitionDaoImpl;
import academy.tochkavhoda.competition.daoimpl.RatingDaoImpl;
import academy.tochkavhoda.competition.exception.ErrorCode;
import academy.tochkavhoda.competition.exception.ServerException;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.CompetitionResult;
import academy.tochkavhoda.competition.model.Grant;
import academy.tochkavhoda.competition.model.Rating;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Подведение итогов конкурса. */
public class CompetitionService {
    private final ApplicationDao applicationDao = new ApplicationDaoImpl();
    private final RatingDao ratingDao = new RatingDaoImpl();
    private final CompetitionDao competitionDao = new CompetitionDaoImpl();
    private final Random random = new Random();

    /**
     * Подводит итоги (момент X): после этого заявки и оценки больше не принимаются.
     * <ol>
     * <li>Заявки ранжируются по средней оценке (по убыванию); при равенстве по запрашиваемой сумме
     * (по возрастанию); при равенстве и того и другого в случайном порядке.
     * Заявка без оценок считается имеющей среднюю оценку 0.</li>
     * <li>Заявки обрабатываются по порядку. Если оценка заявки не больше порога, распределение
     * заканчивается (остаток фонда не распределяется).</li>
     * <li>Заявка получает грант, если её сумма не превышает остаток фонда, иначе пропускается.</li>
     * </ol>
     */
    public ResultService<CompetitionResult> finish(int fund, double threshold) {
        try {
            if (competitionDao.isFinished()) {
                throw new ServerException(ErrorCode.COMPETITION_FINISHED);
            }
            List<Ranked> ranked = new ArrayList<>();
            for (Application application : applicationDao.getAll()) {
                ranked.add(new Ranked(application, averageRating(application)));
            }
            // сначала перемешиваем, затем устойчивая сортировка: равные заявки остаются в случайном порядке
            Collections.shuffle(ranked, random);
            ranked.sort(Comparator.comparingDouble((Ranked r) -> r.average).reversed()
                    .thenComparingInt((Ranked r) -> r.application.getAmount()));

            int remaining = fund;
            List<Grant> grants = new ArrayList<>();
            for (Ranked r : ranked) {
                if (r.average <= threshold) {
                    break;
                }
                int amount = r.application.getAmount();
                if (amount <= remaining) {
                    grants.add(new Grant(r.application, r.average));
                    remaining -= amount;
                }
            }
            CompetitionResult result = new CompetitionResult(grants, remaining);
            competitionDao.saveResult(result);
            return ResultService.success(result);
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    public ResultService<CompetitionResult> getResult() {
        try {
            return ResultService.success(competitionDao.getResult());
        } catch (ServerException e) {
            return ResultService.failure(e);
        }
    }

    private double averageRating(Application application) {
        List<Rating> ratings = ratingDao.getByApplication(application.getId());
        if (ratings.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Rating rating : ratings) {
            sum += rating.getValue();
        }
        return (double) sum / ratings.size();
    }

    private static class Ranked {
        private final Application application;
        private final double average;

        private Ranked(Application application, double average) {
            this.application = application;
            this.average = average;
        }
    }
}
