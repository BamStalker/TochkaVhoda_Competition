package academy.tochkavhoda.competition.service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Сравнение направлений без учёта регистра и лишних пробелов. */
final class DirectionUtils {
    private DirectionUtils() {
    }

    static Set<String> normalize(Collection<String> directions) {
        Set<String> result = new HashSet<>();
        for (String direction : directions) {
            result.add(direction.trim().toLowerCase(Locale.ROOT));
        }
        return result;
    }

    static boolean intersects(Collection<String> first, Collection<String> second) {
        Set<String> firstSet = normalize(first);
        for (String direction : normalize(second)) {
            if (firstSet.contains(direction)) {
                return true;
            }
        }
        return false;
    }
}
