package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.common.datatypes.Wochentag;
import ch.metzenthin.svm.domain.model.entityfields.KursanmeldungFields;
import ch.metzenthin.svm.domain.model.validation.ValidationResult;
import ch.metzenthin.svm.domain.model.validation.ValidationResultsAndSubmitResult;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import ch.metzenthin.svm.persistence.entities.Semester;
import java.sql.Time;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/**
 * @author Martin Schraner
 */
public interface CreateOrUpdateKursanmeldungModel {

  boolean isNeu();

  SaveSuccessfulAndEntityIdOptional getSaveSuccessfulAndKursIdOptional();

  KursanmeldungFields getKursanmeldungFields();

  List<Semester> getSelektierbareSemester();

  Optional<Semester> getInitialSemester();

  List<Mitarbeiter> getSelektierbareLehrkraefte();

  String getInitialAnmeldedatumAsString(Semester selectedSemester);

  Semester getSemesterOfKurs();

  Wochentag getWochentagOfKurs();

  String getZeitBeginnOfKursAsString();

  Mitarbeiter getLehrkraftOfKurs();

  ValidationResult validateSemester(Semester semester);

  ValidationResult validateWochentag(Wochentag wochentag);

  ValidationResult validateZeitBeginn(Time zeitBeginn);

  ValidationResult validateLehrkraft(Mitarbeiter lehrkraft);

  ValidationResult validateAnmeldedatum(Calendar anmeldedatum);

  ValidationResult validateAbmeldedatum(Calendar abmeldedatum);

  ValidationResult validateBemerkungen(String bemerkungen);

  ValidationResultsAndSubmitResult speichern(
      KursanmeldungFields kursanmeldungFields,
      Semester semester,
      Wochentag wochentag,
      String zeitBeginnString,
      Mitarbeiter lehrkraft,
      BooleanSupplier checkForSemesterInPastWarningSupplier);
}
