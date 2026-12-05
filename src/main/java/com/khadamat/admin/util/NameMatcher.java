/*
 * Projet : KHADAMAT
 * Fichier : NameMatcher.java
 * Description : Ressemblance entre le nom du compte et le nom de la carte (accents, majuscules et ordre des mots ignores)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class NameMatcher {

    /** A partir de ce score les deux noms sont considerés comme concordants. */
    public static final int STRONG = 85;
    /** Entre ce seuil et STRONG : a verifier a l'oeil ; en dessous : noms differents. */
    public static final int CHECK = 60;

    private static final int MAX_PERMUTED_WORDS = 6;

    private NameMatcher() {
    }

    /** Minuscules, sans accents ni ponctuation, mots separes par un seul espace. */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}]+", " ").trim();
    }

    /** @return score de 0 (rien en commun) a 100 (memes mots, quel que soit l'ordre) */
    public static int similarity(String a, String b) {
        List<String> first = words(a);
        List<String> second = words(b);
        if (first.isEmpty() || second.isEmpty()) {
            return 0;
        }
        double score = Math.max(wordByWord(first, second), joinedPermutations(first, second));
        return (int) Math.round(100 * score);
    }

    /** Chaque mot du nom le plus court est associe au mot le plus proche de l'autre nom ; un mot en trop coute cher. */
    private static double wordByWord(List<String> first, List<String> second) {
        List<String> small = first.size() <= second.size() ? first : second;
        List<String> large = small == first ? second : first;
        boolean[] used = new boolean[large.size()];
        double total = 0;
        for (String word : small) {
            int best = -1;
            double bestRatio = -1;
            for (int j = 0; j < large.size(); j++) {
                if (!used[j]) {
                    double ratio = ratio(word, large.get(j));
                    if (ratio > bestRatio) {
                        bestRatio = ratio;
                        best = j;
                    }
                }
            }
            used[best] = true;
            total += bestRatio;
        }
        return total / large.size();
    }

    /** Pour « Ben Ali » contre « Benali » : on colle les mots et on essaie tous les ordres du premier nom. */
    private static double joinedPermutations(List<String> first, List<String> second) {
        String target = String.join("", second);
        if (first.size() > MAX_PERMUTED_WORDS) {
            return ratio(String.join("", first), target);
        }
        double[] best = {0};
        permute(new ArrayList<>(first), 0, target, best);
        return best[0];
    }

    private static void permute(List<String> items, int index, String target, double[] best) {
        if (index == items.size()) {
            best[0] = Math.max(best[0], ratio(String.join("", items), target));
            return;
        }
        for (int i = index; i < items.size(); i++) {
            java.util.Collections.swap(items, index, i);
            permute(items, index + 1, target, best);
            java.util.Collections.swap(items, index, i);
        }
    }

    private static List<String> words(String text) {
        String normalized = normalize(text);
        return normalized.isEmpty() ? List.of() : List.of(normalized.split(" "));
    }

    private static double ratio(String x, String y) {
        int longest = Math.max(x.length(), y.length());
        return longest == 0 ? 1 : 1.0 - (double) distance(x, y) / longest;
    }

    /** Distance de Levenshtein : nombre minimal d'insertions, suppressions ou remplacements de lettres. */
    static int distance(String x, String y) {
        int[] previous = new int[y.length() + 1];
        int[] current = new int[y.length() + 1];
        for (int j = 0; j <= y.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= x.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= y.length(); j++) {
                int cost = x.charAt(i - 1) == y.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[y.length()];
    }
}
