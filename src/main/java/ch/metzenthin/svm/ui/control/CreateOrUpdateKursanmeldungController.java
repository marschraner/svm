package ch.metzenthin.svm.ui.control;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.common.datatypes.Wochentag;
import ch.metzenthin.svm.domain.model.CreateOrUpdateKursanmeldungModel;
import ch.metzenthin.svm.domain.model.entityfields.KursanmeldungFields;
import ch.metzenthin.svm.domain.model.validation.ValidationResult;
import ch.metzenthin.svm.domain.model.validation.ValidationResultsAndSubmitResult;
import ch.metzenthin.svm.service.result.SaveKursanmeldungResult;
import ch.metzenthin.svm.ui.view.CreateOrUpdateKursanmeldungView;
import java.awt.event.*;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Martin Schraner
 */
@Slf4j
public class CreateOrUpdateKursanmeldungController
    extends AbstractSubmitDialogController<CreateOrUpdateKursanmeldungView> {

  private static final String FEHLER = "Fehler";

  private final CreateOrUpdateKursanmeldungModel model;

  public CreateOrUpdateKursanmeldungController(
      CreateOrUpdateKursanmeldungModel createOrUpdateKursanmeldungModel, String title) {
    super(createView(title));
    model = createOrUpdateKursanmeldungModel;
    configSpinnerSemester();
    configComboBoxWochentag();
    configTxtZeitBeginn();
    configComboBoxLehrkraft();
    configTxtAnmeldedatum();
    configTxtAbmeldedatum();
    configTxtBemerkungen();
    initialiseViewFields();
  }

  private static CreateOrUpdateKursanmeldungView createView(String title) {
    return new CreateOrUpdateKursanmeldungView(title);
  }

  private void configSpinnerSemester() {
    view.setSpinnerSemesterValues(model.getSelektierbareSemester());
    view.addSpinnerSemesterChangeListener(e -> onSemesterSelected());
  }

  private void onSemesterSelected() {
    log.trace(
        "CreateOrUpdateKursanmeldungController Event Semester selected ={}",
        view.getSpinnerSemesterValue());
    ValidationResult validationResult = model.validateSemester(view.getSpinnerSemesterValue());
    if (!validationResult.isValid()) {
      view.showErrorMessageDialog(validationResult.errorMessage(), FEHLER);
    }
    if (model.isNeu()) {
      setInitialAnmeldedatumInView();
    }
  }

  private void setInitialAnmeldedatumInView() {
    String anmeldedatumInitAsString =
        model.getInitialAnmeldedatumAsString(view.getSpinnerSemesterValue());
    if (anmeldedatumInitAsString != null) {
      view.setTxtAnmeldedatumText(anmeldedatumInitAsString);
    }
  }

  private void configComboBoxWochentag() {
    view.setComboBoxWochentagValues(Wochentag.getAllowedWochentageForKurs());
    // ComboBox auf leeren Wert setzen
    view.setComboBoxWochentagSelectedItem(null);
    view.addComboBoxWochentagActionListener(e -> onWochentagSelected());
  }

  private void onWochentagSelected() {
    log.trace(
        "CreateOrUpdateKursanmeldungController Event Wochentag selected={}",
        view.getComboBoxWochentagSelectedItem());
    ValidationResult validationResult =
        model.validateWochentag(view.getComboBoxWochentagSelectedItem());
    if (!validationResult.isValid()) {
      view.showErrorMessageDialog(validationResult.errorMessage(), FEHLER);
    }
  }

  private void configTxtZeitBeginn() {
    view.addTxtZeitBeginnActionListener(e -> onZeitBeginnEvent());
    view.addTxtZeitBeginnFocusListener(
        new FocusAdapter() {
          @Override
          public void focusLost(FocusEvent e) {
            onZeitBeginnEvent();
          }
        });
  }

  private void onZeitBeginnEvent() {
    log.trace("CreateOrUpdateKursanmeldungController Event ZeitBeginn");
    formatConvertAndValidateTime(
        view.getTxtZeitBeginnText(),
        model::validateZeitBeginn,
        view::setTxtZeitBeginnText,
        view::setErrorLabelZeitBeginnVisible,
        view::setErrorLabelZeitBeginnInvisible);
  }

  private void configComboBoxLehrkraft() {
    view.setComboBoxLehrkraftValues(model.getSelektierbareLehrkraefte());
    // ComboBox auf leeren Wert setzen
    view.setComboBoxLehrkraftSelectedItem(null);
    view.addComboBoxLehrkraftActionListener(e -> onLehrkraftSelected());
  }

  private void onLehrkraftSelected() {
    log.trace(
        "CreateOrUpdateKursanmeldungController Event Lehrkraft selected={}",
        view.getComboBoxLehrkraftSelectedItem());
    ValidationResult validationResult =
        model.validateLehrkraft(view.getComboBoxLehrkraftSelectedItem());
    if (!validationResult.isValid()) {
      view.showErrorMessageDialog(validationResult.errorMessage(), FEHLER);
    }
  }

  private void configTxtAnmeldedatum() {
    view.addTxtAnmeldedatumActionListener(e -> onAnmeldedatumEvent());
    view.addTxtAnmeldedatumFocusListener(
        new FocusAdapter() {
          @Override
          public void focusLost(FocusEvent e) {
            onAnmeldedatumEvent();
          }
        });
  }

  private void onAnmeldedatumEvent() {
    log.trace("CreateOrUpdateKursanmeldungController Event Anmeldedatum");
    formatConvertAndValidateDate(
        view.getTxtAnmeldedatumText(),
        model::validateAnmeldedatum,
        view::setTxtAnmeldedatumText,
        view::setErrorLabelAnmeldedatumVisible,
        view::setErrorLabelAnmeldedatumInvisible);
  }

  private void configTxtAbmeldedatum() {
    view.addTxtAbmeldedatumActionListener(e -> onAbmeldedatumEvent());
    view.addTxtAbmeldedatumFocusListener(
        new FocusAdapter() {
          @Override
          public void focusLost(FocusEvent e) {
            onAbmeldedatumEvent();
          }
        });
  }

  private void onAbmeldedatumEvent() {
    log.trace("CreateOrUpdateKursanmeldungController Event Kursanmeldungende");
    formatConvertAndValidateDate(
        view.getTxtAbmeldedatumText(),
        model::validateAbmeldedatum,
        view::setTxtAbmeldedatumText,
        view::setErrorLabelAbmeldedatumVisible,
        view::setErrorLabelAbmeldedatumInvisible);
  }

  private void configTxtBemerkungen() {
    view.addTxtBemerkungenActionListener(e -> onBemerkungen());
    view.addTxtBemerkungenFocusListener(
        new FocusAdapter() {
          @Override
          public void focusLost(FocusEvent e) {
            onBemerkungen();
          }
        });
  }

  private void onBemerkungen() {
    log.trace("CreateOrUpdateKursanmeldungController Event Bemerkungen");
    formatAndValidateString(
        view.getTxtBemerkungenText(),
        model::validateBemerkungen,
        view::setTxtBemerkungenText,
        view::setErrorLabelBemerkungenVisible,
        view::setErrorLabelBemerkungenInvisible);
  }

  private void initialiseViewFields() {
    if (!model.isNeu()) {
      // Semester, Wochentag, Zeitbeginn und Lehrkraft dürfen nicht bearbeitet werden, da Teil von
      // Kurs und dieser ist Teil der ID!
      view.setSpinnerSemesterEnabled(false);
      view.setSpinnerSemesterValue(model.getSemesterOfKurs());
      view.setComboBoxWochentagEnabled(false);
      view.setComboBoxWochentagSelectedItem(model.getWochentagOfKurs());
      view.setTxtZeitBeginnEnabled(false);
      view.setTxtZeitBeginnText(model.getZeitBeginnOfKursAsString());
      view.setComboBoxLehrkraftEnabled(false);
      view.setComboBoxLehrkraftSelectedItem(model.getLehrkraftOfKurs());
      KursanmeldungFields kursanmeldungFields = model.getKursanmeldungFields();
      view.setTxtAnmeldedatumText(kursanmeldungFields.anmeldedatum());
      view.setTxtAbmeldedatumText(kursanmeldungFields.abmeldedatum());
      view.setTxtBemerkungenText(kursanmeldungFields.bemerkungen());
    } else {
      model.getInitialSemester().ifPresent(semester -> view.setSpinnerSemesterValue(semester));
    }
  }

  @Override
  protected ValidationResultsAndSubmitResult submit() {
    ValidationResultsAndSubmitResult validationResultsAndSubmitResult =
        model.speichern(
            createKursanmeldungFieldsFromView(),
            view.getSpinnerSemesterValue(),
            view.getComboBoxWochentagSelectedItem(),
            view.getTxtZeitBeginnText(),
            view.getComboBoxLehrkraftSelectedItem(),
            () -> {
              int n =
                  view.showWarningYesNoDialog(
                      "Das selektierte Semester liegt in der Vergangenheit. Kursanmeldung trotzdem speichern?",
                      "Semester in Vergangenheit");
              // Button Ja (n == 0): true (trotzdem speichern)
              // Button Nein (n != 0): false (speichern abbrechen)
              return n == 0;
            });
    SaveKursanmeldungResult saveKursanmeldungResult =
        (SaveKursanmeldungResult) validationResultsAndSubmitResult.submitResult();
    if (saveKursanmeldungResult
        == SaveKursanmeldungResult
            .SPEICHERN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN) {
      view.showWarningMessageDialog(
          "Die Kurse des Rechnungsempfängers haben nicht alle die gleiche Anzahl Wochen.\n"
              + "Die Semesterrechnung muss allenfalls manuell nachbearbeitet werden.",
          "Warnung");
    }
    return validationResultsAndSubmitResult;
  }

  private KursanmeldungFields createKursanmeldungFieldsFromView() {
    return new KursanmeldungFields(
        view.getTxtAnmeldedatumText(), view.getTxtAbmeldedatumText(), view.getTxtBemerkungenText());
  }

  @SuppressWarnings("DuplicatedCode")
  @Override
  protected void setErrorLabelVisible(ValidationResult validationResult, Field field) {
    switch (field) {
      case SEMESTER ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelSemesterVisible);
      case TAG ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelWochentagVisible);
      case ZEIT_BEGINN ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelZeitBeginnVisible);
      case LEITUNG ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelLehrkraftVisible);
      case ANMELDEDATUM ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelAnmeldedatumVisible);
      case ABMELDEDATUM ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelAbmeldedatumVisible);
      case BEMERKUNGEN ->
          setErrorLabelVisibleIfRequired(
              validationResult, field, view::setErrorLabelBemerkungenVisible);
      default -> throw new IllegalStateException("Unexpected value: " + field);
    }
  }

  @Override
  protected void setAllErrorLabelsInvisible() {
    view.setErrorLabelSemesterInvisible();
    view.setErrorLabelWochentagInvisible();
    view.setErrorLabelZeitBeginnInvisible();
    view.setErrorLabelLehrkraftInvisible();
    view.setErrorLabelAnmeldedatumInvisible();
    view.setErrorLabelAbmeldedatumInvisible();
    view.setErrorLabelBemerkungenInvisible();
  }
}
