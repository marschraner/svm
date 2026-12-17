package ch.metzenthin.svm.service;

import ch.metzenthin.svm.domain.model.KursanmeldungAndLehrkraefte;
import ch.metzenthin.svm.persistence.entities.Angehoeriger;
import ch.metzenthin.svm.persistence.entities.Kursanmeldung;
import ch.metzenthin.svm.persistence.entities.Schueler;
import ch.metzenthin.svm.persistence.entities.Semester;
import ch.metzenthin.svm.service.result.CalculateMaxAnzahlWochenKursanmeldungenResult;
import ch.metzenthin.svm.service.result.DeleteKursanmeldungResult;
import ch.metzenthin.svm.service.result.SaveKursanmeldungResult;
import ch.metzenthin.svm.service.result.SaveResultAndIdOfSavedEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Hans Stamm
 */
public interface KursanmeldungService {

  boolean existsKursanmeldung(int schuelerId, int kursId);

  boolean existKursanmeldungenForSemesterWithoutAbmeldedatum(int schuelerId, int semesterId);

  boolean existKursanmeldungenBySchuelerId(int schuelerId);

  List<Kursanmeldung> findKursanmeldungenBySchuelerId(int schuelerId);

  List<KursanmeldungAndLehrkraefte> findKursanmeldungenAndLehrkraefteBySchuelerId(int schuelerId);

  Optional<KursanmeldungAndLehrkraefte> findKursanmeldungBySchuelerIdAndKursId(
      int schuelerId, int kursId);

  CalculateMaxAnzahlWochenKursanmeldungenResult calculateMaxAnzahlWochen(
      Schueler schueler, Semester semester);

  Map<Schueler, List<Kursanmeldung>> findKursanmeldungenForSemesterAndRechnungsempfaengerBySchueler(
      Semester semester, Angehoeriger rechnungsempfaenger);

  SaveResultAndIdOfSavedEntity<SaveKursanmeldungResult> saveKursanmeldung(
      Kursanmeldung kursanmeldung);

  DeleteKursanmeldungResult deleteKursanmeldung(Kursanmeldung kursanmeldung);
}
