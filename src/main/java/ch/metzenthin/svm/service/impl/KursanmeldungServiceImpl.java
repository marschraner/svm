package ch.metzenthin.svm.service.impl;

import static ch.metzenthin.svm.common.utils.DateAndTimeUtils.getNumberOfDaysOfPeriod;
import static ch.metzenthin.svm.common.utils.DateAndTimeUtils.getNumberOfWeeksBetween;

import ch.metzenthin.svm.common.datatypes.Wochentag;
import ch.metzenthin.svm.domain.model.KursanmeldungAndLehrkraefte;
import ch.metzenthin.svm.persistence.entities.Angehoeriger;
import ch.metzenthin.svm.persistence.entities.Kurs;
import ch.metzenthin.svm.persistence.entities.Kursanmeldung;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import ch.metzenthin.svm.persistence.entities.Schueler;
import ch.metzenthin.svm.persistence.entities.Semester;
import ch.metzenthin.svm.persistence.repository.KursLehrkraftRepository;
import ch.metzenthin.svm.persistence.repository.KursRepository;
import ch.metzenthin.svm.persistence.repository.KursanmeldungRepository;
import ch.metzenthin.svm.persistence.repository.SchuelerRepository;
import ch.metzenthin.svm.service.AnmeldungService;
import ch.metzenthin.svm.service.KursanmeldungService;
import ch.metzenthin.svm.service.SemesterrechnungService;
import ch.metzenthin.svm.service.result.CalculateAndUpdateAnzahlWochenAndWochenbetragResult;
import ch.metzenthin.svm.service.result.CalculateMaxAnzahlWochenKursanmeldungenResult;
import ch.metzenthin.svm.service.result.DeleteKursanmeldungResult;
import ch.metzenthin.svm.service.result.SaveKursanmeldungResult;
import ch.metzenthin.svm.service.result.SaveResultAndIdOfSavedEntity;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KursanmeldungServiceImpl implements KursanmeldungService {

  private final SemesterrechnungService semesterrechnungService;
  private final AnmeldungService anmeldungService;
  private final KursanmeldungRepository kursanmeldungRepository;
  private final KursLehrkraftRepository kursLehrkraftRepository;
  private final SchuelerRepository schuelerRepository;
  private final KursRepository kursRepository;

  public KursanmeldungServiceImpl(
      @Lazy SemesterrechnungService semesterrechnungService,
      AnmeldungService anmeldungService,
      KursanmeldungRepository kursanmeldungRepository,
      KursLehrkraftRepository kursLehrkraftRepository,
      SchuelerRepository schuelerRepository,
      KursRepository kursRepository) {
    this.semesterrechnungService = semesterrechnungService;
    this.kursanmeldungRepository = kursanmeldungRepository;
    this.kursLehrkraftRepository = kursLehrkraftRepository;
    this.schuelerRepository = schuelerRepository;
    this.kursRepository = kursRepository;
    this.anmeldungService = anmeldungService;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existKursanmeldungenForSemesterWithoutAbmeldedatum(
      int schuelerId, int semesterId) {
    return kursanmeldungRepository.countBySchuelerIdAndSemesterIdAndAbmeldedatumNotNull(
            schuelerId, semesterId)
        > 0;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existKursanmeldungenBySchuelerId(int schuelerId) {
    return kursanmeldungRepository.countBySchuelerId(schuelerId) > 0;
  }

  @Override
  @Transactional(readOnly = true)
  public List<Kursanmeldung> findKursanmeldungenBySchuelerId(int schuelerId) {
    List<Kursanmeldung> kursanmeldungen = kursanmeldungRepository.findBySchuelerId(schuelerId);
    kursanmeldungen.sort(null);
    return kursanmeldungen;
  }

  @Override
  @Transactional(readOnly = true)
  public List<KursanmeldungAndLehrkraefte> findKursanmeldungenAndLehrkraefteBySchuelerId(
      int schuelerId) {

    List<KursanmeldungAndLehrkraefte> kursanmeldungAndLehrkraefte = new ArrayList<>();

    List<Kursanmeldung> kursanmeldungen = kursanmeldungRepository.findBySchuelerId(schuelerId);
    kursanmeldungen.sort(null);

    for (Kursanmeldung kursanmeldung : kursanmeldungen) {
      List<Mitarbeiter> lehrkraefte =
          kursLehrkraftRepository.findLehrkraefteByKursIdOrderByLehrkraefteOrder(
              kursanmeldung.getKurs().getKursId());
      kursanmeldungAndLehrkraefte.add(new KursanmeldungAndLehrkraefte(kursanmeldung, lehrkraefte));
    }

    return kursanmeldungAndLehrkraefte;
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<KursanmeldungAndLehrkraefte> findKursanmeldungBySchuelerIdAndKursId(
      int schuelerId, int kursId) {

    Optional<Kursanmeldung> kursanmeldungOptional =
        kursanmeldungRepository.findBySchuelerIdAndKursId(schuelerId, kursId);
    if (kursanmeldungOptional.isEmpty()) {
      return Optional.empty();
    }

    List<Mitarbeiter> lehrkraefte =
        kursLehrkraftRepository.findLehrkraefteByKursIdOrderByLehrkraefteOrder(kursId);

    return Optional.of(new KursanmeldungAndLehrkraefte(kursanmeldungOptional.get(), lehrkraefte));
  }

  @Override
  @Transactional(readOnly = true)
  public CalculateMaxAnzahlWochenKursanmeldungenResult calculateMaxAnzahlWochen(
      Schueler schueler, Semester semester) {

    List<Kursanmeldung> kursanmeldungen =
        kursanmeldungRepository.findBySchuelerIdAndSemesterId(
            schueler.getPersonId(), semester.getSemesterId());
    Set<Integer> anzahlWochenKursanmeldungenSet =
        kursanmeldungen.stream()
            .map(kursanmeldung -> calculateAnzahlWochen(kursanmeldung, semester))
            .collect(Collectors.toSet());

    Optional<Integer> maxAnzahlWochenOptional =
        anzahlWochenKursanmeldungenSet.stream().max(Integer::compareTo);
    Integer maxAnzahlWochen = maxAnzahlWochenOptional.orElse(0);
    boolean kursanmeldungenWithDifferentAnzahlWochen = anzahlWochenKursanmeldungenSet.size() > 1;
    return new CalculateMaxAnzahlWochenKursanmeldungenResult(
        maxAnzahlWochen, kursanmeldungenWithDifferentAnzahlWochen);
  }

  @Override
  @Transactional(readOnly = true)
  public Map<Schueler, List<Kursanmeldung>>
      findKursanmeldungenForSemesterAndRechnungsempfaengerBySchueler(
          Semester semester, Angehoeriger rechnungsempfaenger) {

    List<Kursanmeldung> kursanmeldungen =
        kursanmeldungRepository.findBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId(
            semester.getSemesterId(), rechnungsempfaenger.getPersonId());
    return kursanmeldungen.stream()
        .collect(
            Collectors.groupingBy(
                Kursanmeldung::getSchueler,
                Collectors.mapping(kursanmeldung -> kursanmeldung, Collectors.toList())));
  }

  @Override
  @Transactional
  public SaveResultAndIdOfSavedEntity<SaveKursanmeldungResult> saveKursanmeldung(
      Kursanmeldung kursanmeldung) {

    Optional<Schueler> schuelerOptional =
        schuelerRepository.findById(kursanmeldung.getSchueler().getPersonId());
    if (schuelerOptional.isEmpty()) {
      return new SaveResultAndIdOfSavedEntity<>(
          SaveKursanmeldungResult.SCHUELER_DURCH_ANDEREN_BENUTZER_GELOESCHT, -1);
    }

    Optional<Kurs> kursOptional = kursRepository.findById(kursanmeldung.getKurs().getKursId());
    if (kursOptional.isEmpty()) {
      return new SaveResultAndIdOfSavedEntity<>(
          SaveKursanmeldungResult.KURS_DURCH_ANDEREN_BENUTZER_GELOESCHT, -1);
    }

    kursanmeldung.setSchueler(schuelerOptional.get());
    kursanmeldung.setKurs(kursOptional.get());

    return saveKursanmeldungAndUpdateSemesterrechnung(kursanmeldung);
  }

  private SaveResultAndIdOfSavedEntity<SaveKursanmeldungResult>
      saveKursanmeldungAndUpdateSemesterrechnung(Kursanmeldung kursanmeldung) {

    kursanmeldung = kursanmeldungRepository.save(kursanmeldung);

    Angehoeriger rechnungsempfaenger = kursanmeldung.getSchueler().getRechnungsempfaenger();
    Semester semester = kursanmeldung.getKurs().getSemester();
    CalculateAndUpdateAnzahlWochenAndWochenbetragResult
        calculateAndUpdateAnzahlWochenAndWochenbetragResult =
            semesterrechnungService.calculateAndUpdateAnzahlWochenAndWochenbetrag(
                semester, Optional.empty(), rechnungsempfaenger);

    SaveKursanmeldungResult saveKursanmeldungResult =
        calculateAndUpdateAnzahlWochenAndWochenbetragResult
                .kursanmeldungenMitUnterschiedlicherAnzahlWochen()
            ? SaveKursanmeldungResult
                .SPEICHERN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN
            : SaveKursanmeldungResult.SPEICHERN_ERFOLGREICH_KURSE_MIT_GLEICHER_ANZAHL_WOCHEN;

    return new SaveResultAndIdOfSavedEntity<>(
        saveKursanmeldungResult, kursanmeldung.getKurs().getKursId());
  }

  @Override
  @Transactional
  public SaveResultAndIdOfSavedEntity<SaveKursanmeldungResult> createAndSaveKursanmeldung(
      Semester semester,
      Schueler schueler,
      Wochentag wochentag,
      Time zeitBeginn,
      Mitarbeiter lehrkraft,
      Calendar anmeldedatum,
      Calendar abmeldedatum,
      String bemerkungen) {

    Optional<Kurs> kursOptional =
        kursRepository.findBySemesterIdAndWochentagAndZeitBeginnAndLehrkraftId(
            semester.getSemesterId(), wochentag, zeitBeginn, lehrkraft.getPersonId());
    if (kursOptional.isEmpty()) {
      return new SaveResultAndIdOfSavedEntity<>(SaveKursanmeldungResult.KURS_EXISTIERT_NICHT, -1);
    }

    Optional<Schueler> schuelerOptional = schuelerRepository.findById(schueler.getPersonId());
    if (schuelerOptional.isEmpty()) {
      return new SaveResultAndIdOfSavedEntity<>(
          SaveKursanmeldungResult.SCHUELER_DURCH_ANDEREN_BENUTZER_GELOESCHT, -1);
    }

    if (kursanmeldungRepository.countKursanmeldungenBySchuelerIdAndKursId(
            schueler.getPersonId(), kursOptional.get().getKursId())
        > 0) {
      return new SaveResultAndIdOfSavedEntity<>(SaveKursanmeldungResult.KURS_BEREITS_ERFASST, -1);
    }

    if (!anmeldungService.isSchuelerAngemeldetOn(schueler.getPersonId(), anmeldedatum)) {
      return new SaveResultAndIdOfSavedEntity<>(SaveKursanmeldungResult.SCHUELER_ABGEMELDET, -1);
    }

    Kursanmeldung kursanmeldung =
        new Kursanmeldung(
            schuelerOptional.get(), kursOptional.get(), anmeldedatum, abmeldedatum, bemerkungen);

    return saveKursanmeldungAndUpdateSemesterrechnung(kursanmeldung);
  }

  @Override
  @Transactional
  public DeleteKursanmeldungResult deleteKursanmeldung(Kursanmeldung kursanmeldung) {
    Angehoeriger rechnungsempfaenger = kursanmeldung.getSchueler().getRechnungsempfaenger();
    Semester semester = kursanmeldung.getKurs().getSemester();

    kursanmeldungRepository.deleteBySchuelerIdAndKursId(
        kursanmeldung.getSchueler().getPersonId(), kursanmeldung.getKurs().getKursId());

    CalculateAndUpdateAnzahlWochenAndWochenbetragResult
        calculateAndUpdateAnzahlWochenAndWochenbetragResult =
            semesterrechnungService.calculateAndUpdateAnzahlWochenAndWochenbetrag(
                semester, Optional.empty(), rechnungsempfaenger);

    return calculateAndUpdateAnzahlWochenAndWochenbetragResult
            .kursanmeldungenMitUnterschiedlicherAnzahlWochen()
        ? DeleteKursanmeldungResult.LOESCHEN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN
        : DeleteKursanmeldungResult.LOESCHEN_ERFOLGREICH_KURSE_MIT_GLEICHER_ANZAHL_WOCHEN;
  }

  @SuppressWarnings("java:S3776")
  static int calculateAnzahlWochen(Kursanmeldung kursanmeldung, Semester semester) {

    int anzahlWochenKursanmeldung = semester.getAnzahlSchulwochen();

    // Später angemeldet?
    if (kursanmeldung.getAnmeldedatum() != null
        && kursanmeldung.getAnmeldedatum().after(semester.getSemesterbeginn())) {

      // Klonen, da ein Anmeldedatum innerhalb Ferien auf darauffolgenden Schulanfang geändert wird
      Calendar anmeldedatum = (Calendar) kursanmeldung.getAnmeldedatum().clone();

      // Anmeldedatum innerhalb 1. Schulferien -> Anmeldedatum auf darauffolgenden Schulanfang
      // ändern
      if (semester.getFerienbeginn1() != null
          && semester.getFerienende1() != null
          && (anmeldedatum.equals(semester.getFerienbeginn1())
              || anmeldedatum.after(semester.getFerienbeginn1()))
          && (anmeldedatum.equals(semester.getFerienende1())
              || anmeldedatum.before(semester.getFerienende1()))) {
        anmeldedatum = (Calendar) semester.getFerienende1().clone();
        anmeldedatum.add(Calendar.DAY_OF_YEAR, 1);
      }

      // Anmeldedatum innerhalb 2. Schulferien -> Anmeldedatum auf darauffolgenden Schulanfang
      // ändern
      if (semester.getFerienbeginn2() != null
          && semester.getFerienende2() != null
          && (anmeldedatum.equals(semester.getFerienbeginn2())
              || anmeldedatum.after(semester.getFerienbeginn2()))
          && (anmeldedatum.equals(semester.getFerienende2())
              || anmeldedatum.before(semester.getFerienende2()))) {
        anmeldedatum = (Calendar) semester.getFerienende2().clone();
        anmeldedatum.add(Calendar.DAY_OF_YEAR, 1);
      }

      anzahlWochenKursanmeldung -=
          getNumberOfDaysOfPeriod(semester.getSemesterbeginn(), anmeldedatum) / 7;

      // Anmeldedatum nach Ende der 1. Schulferien
      if (semester.getFerienbeginn1() != null
          && semester.getFerienende1() != null
          && anmeldedatum.after(semester.getFerienende1())) {
        anzahlWochenKursanmeldung +=
            getNumberOfWeeksBetween(semester.getFerienbeginn1(), semester.getFerienende1());
      }

      // Anmeldedatum nach Ende der 2. Schulferien
      if (semester.getFerienbeginn2() != null
          && semester.getFerienende2() != null
          && anmeldedatum.after(semester.getFerienende2())) {
        anzahlWochenKursanmeldung +=
            getNumberOfWeeksBetween(semester.getFerienbeginn2(), semester.getFerienende2());
      }

      // Wochentag des Anmeldedatums nach Wochentag des Kurses?
      if (anmeldedatum.get(Calendar.DAY_OF_WEEK)
              > kursanmeldung.getKurs().getWochentag().getDayOfWeekCalendar()
          // DAY_OF_WEEK von Sonntag ist 1!
          || anmeldedatum.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
        anzahlWochenKursanmeldung--;
      }
    }

    // Früher abgemeldet?
    if (kursanmeldung.getAbmeldedatum() != null
        && kursanmeldung.getAbmeldedatum().before(semester.getSemesterende())) {

      // Klonen, da ein Abmeldedatum innerhalb Ferien auf vorhergehendes Schulende geändert wird
      Calendar abmeldedatum = (Calendar) kursanmeldung.getAbmeldedatum().clone();

      // Abmeldedatum innerhalb 2. Schulferien -> Abmeldedatum auf vorhergehendes Schulende ändern
      if (semester.getFerienbeginn2() != null
          && semester.getFerienende2() != null
          && (abmeldedatum.equals(semester.getFerienbeginn2())
              || abmeldedatum.after(semester.getFerienbeginn2()))
          && (abmeldedatum.equals(semester.getFerienende2())
              || abmeldedatum.before(semester.getFerienende2()))) {
        abmeldedatum = (Calendar) semester.getFerienbeginn2().clone();
        abmeldedatum.add(Calendar.DAY_OF_YEAR, -1);
      }

      // Abmeldedatum innerhalb 1. Schulferien -> Abmeldedatum auf vorhergehendes Schulende ändern
      if (semester.getFerienbeginn1() != null
          && semester.getFerienende1() != null
          && (abmeldedatum.equals(semester.getFerienbeginn1())
              || abmeldedatum.after(semester.getFerienbeginn1()))
          && (abmeldedatum.equals(semester.getFerienende1())
              || abmeldedatum.before(semester.getFerienende1()))) {
        abmeldedatum = (Calendar) semester.getFerienbeginn1().clone();
        abmeldedatum.add(Calendar.DAY_OF_YEAR, -1);
      }

      anzahlWochenKursanmeldung -=
          getNumberOfDaysOfPeriod(abmeldedatum, semester.getSemesterende()) / 7;

      // Abmeldedatum vor Beginn der 1. Schulferien
      if (semester.getFerienbeginn1() != null
          && semester.getFerienende1() != null
          && abmeldedatum.before(semester.getFerienbeginn1())) {
        anzahlWochenKursanmeldung +=
            getNumberOfWeeksBetween(semester.getFerienbeginn1(), semester.getFerienende1());
      }

      // Abmeldedatum vor Beginn der 2. Schulferien
      if (semester.getFerienbeginn2() != null
          && semester.getFerienende2() != null
          && abmeldedatum.before(semester.getFerienbeginn2())) {
        anzahlWochenKursanmeldung +=
            getNumberOfWeeksBetween(semester.getFerienbeginn2(), semester.getFerienende2());
      }

      // Wochentag des Abmeldedatums vor Wochentag des Kurses oder ein Sonntag?
      if (abmeldedatum.get(Calendar.DAY_OF_WEEK)
          < kursanmeldung.getKurs().getWochentag().getDayOfWeekCalendar()) {
        // Sonntag schon dabei, da DAY_OF_WEEK von Sonntag ist 1!
        anzahlWochenKursanmeldung--;
      }
    }

    return anzahlWochenKursanmeldung;
  }
}
