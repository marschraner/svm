package ch.metzenthin.svm.service.result;

/**
 * @author Martin Schraner
 */
public record CalculateAndUpdateAnzahlWochenAndWochenbetragResult(
    boolean kursanmeldungenMitUnterschiedlicherAnzahlWochen,
    int numberOfSemesterrechnungenUpdated) {}
