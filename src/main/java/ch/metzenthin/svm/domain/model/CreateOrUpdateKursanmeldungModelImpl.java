package ch.metzenthin.svm.domain.model;

import static ch.metzenthin.svm.common.utils.Converter.asString;
import static ch.metzenthin.svm.domain.model.validation.ValidationUtils.validateLengthIfNotEmpty;
import static ch.metzenthin.svm.domain.model.validation.ValidationUtils.validateNotNull;
import static ch.metzenthin.svm.domain.model.validation.ValidationUtils.validateNotNullAndWithinPeriod;
import static ch.metzenthin.svm.domain.model.validation.ValidationUtils.validatePeriodWithOptionalEnde;
import static ch.metzenthin.svm.domain.model.validation.ValidationUtils.validateWithinPeriod;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.common.datatypes.Schuljahre;
import ch.metzenthin.svm.common.datatypes.Semesterbezeichnung;
import ch.metzenthin.svm.common.datatypes.Wochentag;
import ch.metzenthin.svm.domain.model.conversion.ConversionResult;
import ch.metzenthin.svm.domain.model.conversion.ConvertedFieldsAndConversionResults;
import ch.metzenthin.svm.domain.model.conversion.TimeConverter;
import ch.metzenthin.svm.domain.model.entityfields.ConvertedKursanmeldungFields;
import ch.metzenthin.svm.domain.model.entityfields.KursanmeldungFields;
import ch.metzenthin.svm.domain.model.validation.ValidationResult;
import ch.metzenthin.svm.domain.model.validation.ValidationResultsAndSubmitResult;
import ch.metzenthin.svm.persistence.entities.Kurs;
import ch.metzenthin.svm.persistence.entities.Kursanmeldung;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import ch.metzenthin.svm.persistence.entities.Schueler;
import ch.metzenthin.svm.persistence.entities.Semester;
import ch.metzenthin.svm.service.AnmeldungService;
import ch.metzenthin.svm.service.KursLehrkraftService;
import ch.metzenthin.svm.service.KursService;
import ch.metzenthin.svm.service.KursanmeldungService;
import ch.metzenthin.svm.service.MitarbeiterService;
import ch.metzenthin.svm.service.SemesterService;
import ch.metzenthin.svm.service.result.SaveKursanmeldungResult;
import ch.metzenthin.svm.service.result.SaveResultAndIdOfSavedEntity;
import jakarta.persistence.OptimisticLockException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import org.springframework.dao.OptimisticLockingFailureException;

/**
 * @author Hans Stamm
 */
public class CreateOrUpdateKursanmeldungModelImpl implements CreateOrUpdateKursanmeldungModel {

  private final boolean neu;
  private final Schueler schueler;
  private final Kursanmeldung kursanmeldung;
  private Mitarbeiter lehrkraft;
  private SaveSuccessfulAndEntityIdOptional saveSuccessfulAndKursIdOptional;
  private final KursanmeldungService kursanmeldungService;
  private final AnmeldungService anmeldungService;
  private final KursService kursService;
  private final SemesterService semesterService;
  private final MitarbeiterService mitarbeiterService;
  private final KursLehrkraftService kursLehrkraftService;

  @SuppressWarnings({"OptionalUsedAsFieldOrParameterType", "java:S107"})
  public CreateOrUpdateKursanmeldungModelImpl(
      Schueler schueler,
      Optional<Kursanmeldung> kursanmeldungToBeModifiedOptional,
      KursanmeldungService kursanmeldungService,
      AnmeldungService anmeldungService,
      KursService kursService,
      SemesterService semesterService,
      MitarbeiterService mitarbeiterService,
      KursLehrkraftService kursLehrkraftService) {
    this.neu = kursanmeldungToBeModifiedOptional.isEmpty();
    this.schueler = schueler;
    this.kursanmeldung = kursanmeldungToBeModifiedOptional.orElseGet(Kursanmeldung::new);
    this.kursanmeldungService = kursanmeldungService;
    this.anmeldungService = anmeldungService;
    this.kursService = kursService;
    this.semesterService = semesterService;
    this.mitarbeiterService = mitarbeiterService;
    this.kursLehrkraftService = kursLehrkraftService;
    if (kursanmeldungToBeModifiedOptional.isPresent()) {
      List<Mitarbeiter> lehrkraefte =
          kursLehrkraftService.findSortedLehrkraefteByKursId(kursanmeldung.getKurs().getKursId());
      if (!lehrkraefte.isEmpty()) {
        this.lehrkraft = lehrkraefte.get(0);
      } else {
        this.lehrkraft = null;
      }
    } else {
      this.lehrkraft = null;
    }
    Integer kursId = kursanmeldung.getKurs() != null ? kursanmeldung.getKurs().getKursId() : null;
    saveSuccessfulAndKursIdOptional =
        new SaveSuccessfulAndEntityIdOptional(
            false, (kursId != null) ? Optional.of(kursId) : Optional.empty());
  }

  @Override
  public boolean isNeu() {
    return neu;
  }

  @Override
  public SaveSuccessfulAndEntityIdOptional getSaveSuccessfulAndKursIdOptional() {
    return saveSuccessfulAndKursIdOptional;
  }

  @Override
  public KursanmeldungFields getKursanmeldungFields() {
    return KursanmeldungFields.of(kursanmeldung);
  }

  @Override
  public List<Semester> getSelektierbareSemester() {
    if (isNeu()) {
      return semesterService.findAllSemesters();
    }
    return List.of(kursanmeldung.getKurs().getSemester());
  }

  @Override
  public Optional<Semester> getInitialSemester() {
    return semesterService.determineInitSemesterForSemesterSelectionComponents(40);
  }

  @Override
  public List<Mitarbeiter> getSelektierbareLehrkraefte() {
    if (isNeu()) {
      return mitarbeiterService.findAktiveLehrkraefte();
    }
    return kursLehrkraftService.findSortedLehrkraefteByKursId(kursanmeldung.getKurs().getKursId());
  }

  @Override
  public String getInitialAnmeldedatumAsString(Semester semester) {
    if (semester != null) {
      // Prüfen, ob Schüler Kursanmeldungen im vorhergehenden Semester ohne Abmeldung hat. Wenn ja
      // Semesterbeginn zurückgeben, sonst null.
      Optional<Semester> previousSemesterOptional = semesterService.findPreviousSemester(semester);
      if (previousSemesterOptional.isPresent()
          && kursanmeldungService.existKursanmeldungenForSemesterWithoutAbmeldedatum(
              schueler.getPersonId(), previousSemesterOptional.get().getSemesterId())) {
        return asString(semester.getSemesterbeginn());
      }
    }
    return null;
  }

  @Override
  public Semester getSemesterOfKurs() {
    Kurs kursanmeldungKurs = kursanmeldung.getKurs();
    if (kursanmeldungKurs != null) {
      return kursanmeldungKurs.getSemester();
    }
    return null;
  }

  @Override
  public Wochentag getWochentagOfKurs() {
    Kurs kursanmeldungKurs = kursanmeldung.getKurs();
    if (kursanmeldungKurs != null) {
      return kursanmeldungKurs.getWochentag();
    }
    return null;
  }

  @Override
  public String getZeitBeginnOfKursAsString() {
    Kurs kursanmeldungKurs = kursanmeldung.getKurs();
    if (kursanmeldungKurs != null) {
      return asString(kursanmeldungKurs.getZeitBeginn());
    }
    return "";
  }

  @Override
  public Mitarbeiter getLehrkraftOfKurs() {
    return lehrkraft;
  }

  @Override
  public ValidationResult validateSemester(Semester semester) {
    return validateNotNull(semester, Field.SEMESTER);
  }

  @Override
  public ValidationResult validateWochentag(Wochentag wochentag) {
    return validateNotNull(wochentag, Field.TAG);
  }

  @Override
  public ValidationResult validateZeitBeginn(Time zeitBeginn) {
    return validateNotNull(zeitBeginn, Field.ZEIT_BEGINN);
  }

  @Override
  public ValidationResult validateLehrkraft(Mitarbeiter lehrkraft) {
    return validateNotNull(lehrkraft, Field.LEITUNG);
  }

  @Override
  public ValidationResult validateAnmeldedatum(Calendar anmeldedatum) {
    return validateNotNullAndWithinPeriod(
        anmeldedatum,
        new GregorianCalendar(Schuljahre.SCHULJAHR_VALID_MIN, Calendar.JANUARY, 1),
        new GregorianCalendar(Schuljahre.SCHULJAHR_VALID_MAX + 1, Calendar.DECEMBER, 31),
        Field.ANMELDEDATUM);
  }

  @Override
  public ValidationResult validateAbmeldedatum(Calendar abmeldedatum) {
    return validateWithinPeriod(
        abmeldedatum,
        new GregorianCalendar(Schuljahre.SCHULJAHR_VALID_MIN, Calendar.JANUARY, 1),
        new GregorianCalendar(Schuljahre.SCHULJAHR_VALID_MAX + 1, Calendar.DECEMBER, 31),
        Field.ABMELDEDATUM);
  }

  @Override
  public ValidationResult validateBemerkungen(String bemerkungen) {
    return validateLengthIfNotEmpty(bemerkungen, 2, 100, Field.BEMERKUNGEN);
  }

  // Übergreifende Validierungen
  private ValidationResult validateKursNotNull(Kurs kurs) {
    if (kurs == null) {
      return new ValidationResult(
          "Kurs existiert nicht.",
          Set.of(Field.SEMESTER, Field.TAG, Field.ZEIT_BEGINN, Field.LEITUNG));
    }
    return new ValidationResult();
  }

  private ValidationResult validateKursNotBereitsErfasst(int kursId) {
    if (isNeu() && kursanmeldungService.existsKursanmeldung(schueler.getPersonId(), kursId)) {
      return new ValidationResult(
          "Kurs bereits erfasst.",
          Set.of(Field.SEMESTER, Field.TAG, Field.ZEIT_BEGINN, Field.LEITUNG));
    }
    return new ValidationResult();
  }

  private ValidationResult validateSchuelerIsAngemeldet(Calendar anmeldedatum) {
    if (!anmeldungService.isSchuelerAngemeldetOn(schueler.getPersonId(), anmeldedatum)) {
      return new ValidationResult(
          "Der Schüler muss für das Semester beim Kindertheater angemeldet sein.",
          Set.of(Field.ANMELDEDATUM));
    }
    return new ValidationResult();
  }

  private static ValidationResult validateAnmeldedatumAbmeldedatumPeriod(
      Calendar anmeldedatum, Calendar abmeldedatum) {
    return validatePeriodWithOptionalEnde(
        anmeldedatum, abmeldedatum, Field.ANMELDEDATUM, Field.ABMELDEDATUM);
  }

  private ValidationResult validateAnmeldedatumAbmeldedatumWithinSemester(
      Calendar anmeldedatum, Calendar abmeldedatum, Semester semester) {
    Calendar semesterbeginn = semester.getSemesterbeginn();
    Calendar semesterende = semester.getSemesterende();
    ValidationResult validationResult =
        validateWithinPeriod(anmeldedatum, semesterbeginn, semesterende, Field.ANMELDEDATUM);
    if (!validationResult.isValid()) {
      return validationResult;
    }
    Calendar latestValidAbmeldedatum = getLatestValidAbmeldedatum(semester);
    return validateWithinPeriod(
        abmeldedatum, semesterbeginn, latestValidAbmeldedatum, Field.ABMELDEDATUM);
  }

  private Calendar getLatestValidAbmeldedatum(Semester currentSemester) {
    // Spätestes gültiges Abmeldedatum ist ein Tag vor Beginn des neuen Semesters
    Calendar nextSemesterBeginn;
    Optional<Semester> nextSemesterOptional = semesterService.findNextSemester(currentSemester);
    if (nextSemesterOptional.isPresent()) {
      nextSemesterBeginn = (Calendar) nextSemesterOptional.get().getSemesterbeginn().clone();
    } else {
      nextSemesterBeginn = (Calendar) currentSemester.getSemesterende().clone();
      if (currentSemester.getSemesterbezeichnung() == Semesterbezeichnung.ERSTES_SEMESTER) {
        nextSemesterBeginn.add(Calendar.DAY_OF_YEAR, 16); // 2 Wochen Sportferien
      } else {
        nextSemesterBeginn.add(Calendar.DAY_OF_YEAR, 37);
      }
    }
    nextSemesterBeginn.add(Calendar.DAY_OF_YEAR, -1);
    return nextSemesterBeginn;
  }

  @Override
  public ValidationResultsAndSubmitResult speichern(
      KursanmeldungFields kursanmeldungFields,
      Semester semester,
      Wochentag wochentag,
      String zeitBeginnString,
      Mitarbeiter lehrkraft,
      BooleanSupplier checkForSemesterInPastWarningSupplier) {

    ConvertedFieldsAndConversionResults<ConvertedKursanmeldungFields>
        convertedKursanmeldungFieldsAndConversionResults = convertAll(kursanmeldungFields);
    List<ValidationResult> invalidConversionResultsAsValidationResults = new ArrayList<>();
    if (!convertedKursanmeldungFieldsAndConversionResults.isValid()) {
      invalidConversionResultsAsValidationResults.addAll(
          convertedKursanmeldungFieldsAndConversionResults
              .getInvalidConversionResultsAsValidationResults());
    }
    ConversionResult<Time> convertedZeitBeginn =
        TimeConverter.convertToTime("zeitBeginn", zeitBeginnString);
    if (!convertedZeitBeginn.isValid()) {
      invalidConversionResultsAsValidationResults.add(
          new ValidationResult(
              convertedZeitBeginn.errorMessage(), Set.of(convertedZeitBeginn.getField())));
    }
    if (!invalidConversionResultsAsValidationResults.isEmpty()) {
      return new ValidationResultsAndSubmitResult(invalidConversionResultsAsValidationResults);
    }

    ConvertedKursanmeldungFields convertedKursanmeldungFields =
        convertedKursanmeldungFieldsAndConversionResults.convertedFields();

    Kurs kurs =
        kursService
            .findKursBySemesterAndWochentagAndZeitBeginnAndLehrkraft(
                semester, wochentag, convertedZeitBeginn.convertedValue(), lehrkraft)
            .orElse(null);

    List<ValidationResult> validationResults =
        validateAll(
            convertedKursanmeldungFields,
            semester,
            wochentag,
            convertedZeitBeginn,
            lehrkraft,
            kurs);
    if (!ValidationResult.allValidationResultsValid(validationResults)) {
      return new ValidationResultsAndSubmitResult(validationResults);
    }

    boolean noWarningsOrWarningsIgnored =
        checkForWarnings(checkForSemesterInPastWarningSupplier, semester);
    if (!noWarningsOrWarningsIgnored) {
      return new ValidationResultsAndSubmitResult(
          List.of(), SaveKursanmeldungResult.SPEICHERN_ABBRECHEN_NACH_WARNUNG);
    }

    updateModel(convertedKursanmeldungFields, kurs, lehrkraft);

    SaveKursanmeldungResult saveKursanmeldungResult = saveKursanmeldung();
    return new ValidationResultsAndSubmitResult(validationResults, saveKursanmeldungResult);
  }

  private static ConvertedFieldsAndConversionResults<ConvertedKursanmeldungFields> convertAll(
      KursanmeldungFields kursanmeldungFields) {
    return kursanmeldungFields.convert();
  }

  private List<ValidationResult> validateAll(
      ConvertedKursanmeldungFields convertedKursanmeldungFields,
      Semester semester,
      Wochentag wochentag,
      ConversionResult<Time> convertedZeitBeginn,
      Mitarbeiter lehrkraft,
      Kurs kurs) {
    List<ValidationResult> validationResults = new ArrayList<>();

    // Einzelne Felder validieren
    validationResults.add(validateSemester(semester));
    validationResults.add(validateWochentag(wochentag));
    validationResults.add(validateZeitBeginn(convertedZeitBeginn.convertedValue()));
    validationResults.add(validateLehrkraft(lehrkraft));
    validationResults.add(validateAnmeldedatum(convertedKursanmeldungFields.anmeldedatum()));
    validationResults.add(validateAbmeldedatum(convertedKursanmeldungFields.abmeldedatum()));
    validationResults.add(validateBemerkungen(convertedKursanmeldungFields.bemerkungen()));

    boolean errorsFound =
        validationResults.stream().anyMatch(validationResult -> !validationResult.isValid());
    if (errorsFound) {
      return validationResults;
    }

    // Alle Felder sind validiert, jetzt die übergreifenden Validierungen durchführen
    ValidationResult validationResultKursNotNull = validateKursNotNull(kurs);
    validationResults.add(validationResultKursNotNull);
    if (!validationResultKursNotNull.isValid()) {
      // Weitere Validierungen machen keinen Sinn, wenn Kurs nicht existiert!
      return validationResults;
    }
    validationResults.add(validateKursNotBereitsErfasst(kurs.getKursId()));
    validationResults.add(
        validateSchuelerIsAngemeldet(convertedKursanmeldungFields.anmeldedatum()));
    validationResults.add(
        validateAnmeldedatumAbmeldedatumPeriod(
            convertedKursanmeldungFields.anmeldedatum(),
            convertedKursanmeldungFields.abmeldedatum()));
    validationResults.add(
        validateAnmeldedatumAbmeldedatumWithinSemester(
            convertedKursanmeldungFields.anmeldedatum(),
            convertedKursanmeldungFields.abmeldedatum(),
            semester));

    return validationResults;
  }

  private boolean checkForWarnings(
      BooleanSupplier checkForSemesterInPastWarningSupplier, Semester semester) {
    if (semesterService.checkWhetherSemesterIsInPast(semester)) {
      // Das Semester der zu speichernden Kursanmeldung liegt in der Vergangenheit. Zurück an den
      // Aufrufer zum Entscheid, ob die Kursanmeldung trotzdem gespeichert werden soll.
      return checkForSemesterInPastWarningSupplier.getAsBoolean();
    }
    return true;
  }

  void updateModel(
      ConvertedKursanmeldungFields convertedKursanmeldungFields, Kurs kurs, Mitarbeiter lehrkraft) {
    convertedKursanmeldungFields.mergeIntoEntity(kursanmeldung);
    kursanmeldung.setSchueler(schueler);
    kursanmeldung.setKurs(kurs);
    this.lehrkraft = lehrkraft;
  }

  private SaveKursanmeldungResult saveKursanmeldung() {
    SaveKursanmeldungResult saveKursanmeldungResult;
    try {
      SaveResultAndIdOfSavedEntity<SaveKursanmeldungResult> saveResultAndIdOfSavedEntity =
          kursanmeldungService.saveKursanmeldung(kursanmeldung);
      saveKursanmeldungResult = saveResultAndIdOfSavedEntity.saveResult();
      saveSuccessfulAndKursIdOptional =
          new SaveSuccessfulAndEntityIdOptional(
              saveKursanmeldungResult.isSubmitSuccessful(),
              Optional.of(saveResultAndIdOfSavedEntity.idOfSavedEntity()));
    } catch (OptimisticLockException | OptimisticLockingFailureException e) {
      saveKursanmeldungResult =
          SaveKursanmeldungResult.KURSANMELDUNG_DURCH_ANDEREN_BENUTZER_VERAENDERT;
    }
    return saveKursanmeldungResult;
  }
}
