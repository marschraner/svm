package ch.metzenthin.svm.ui.view;

import ch.metzenthin.svm.common.datatypes.Wochentag;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import ch.metzenthin.svm.persistence.entities.Semester;
import ch.metzenthin.svm.ui.components.ComboBoxWithErrorLabelComponent;
import ch.metzenthin.svm.ui.components.CreateOrUpdateKursanmeldungDialog;
import ch.metzenthin.svm.ui.components.SpinnerWithErrorLabelComponent;
import ch.metzenthin.svm.ui.components.TextFieldWithErrorLabelComponent;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import java.util.List;
import javax.swing.event.ChangeListener;

/**
 * @author Hans Stamm
 */
public class CreateOrUpdateKursanmeldungView
    extends AbstractSubmitDialogView<CreateOrUpdateKursanmeldungDialog> {

  private final SpinnerWithErrorLabelComponent<Semester> spinnerSemesterWithErrorLabel;
  private final ComboBoxWithErrorLabelComponent<Wochentag> wochentagComboBoxWithErrorLabel;
  private final TextFieldWithErrorLabelComponent zeitBeginnWithErrorLabel;
  private final ComboBoxWithErrorLabelComponent<Mitarbeiter> lehrkraftComboBoxWithErrorLabel;
  private final TextFieldWithErrorLabelComponent anmeldedatumWithErrorLabel;
  private final TextFieldWithErrorLabelComponent abmeldedatumWithErrorLabel;
  private final TextFieldWithErrorLabelComponent bemerkungenWithErrorLabel;

  public CreateOrUpdateKursanmeldungView(String title) {
    super(new CreateOrUpdateKursanmeldungDialog(title));
    this.spinnerSemesterWithErrorLabel =
        new SpinnerWithErrorLabelComponent<>(
            dialog.getSpinnerSemester(), dialog.getErrLblSemester());
    this.wochentagComboBoxWithErrorLabel =
        new ComboBoxWithErrorLabelComponent<>(
            dialog.getComboBoxWochentag(), dialog.getErrLblWochentag());
    this.zeitBeginnWithErrorLabel =
        new TextFieldWithErrorLabelComponent(
            dialog.getTxtZeitBeginn(), dialog.getErrLblZeitBeginn());
    this.lehrkraftComboBoxWithErrorLabel =
        new ComboBoxWithErrorLabelComponent<>(
            dialog.getComboBoxLehrkraft(), dialog.getErrLblLehrkraft());
    this.anmeldedatumWithErrorLabel =
        new TextFieldWithErrorLabelComponent(
            dialog.getTxtAnmeldedatum(), dialog.getErrLblAnmeldedatum());
    this.abmeldedatumWithErrorLabel =
        new TextFieldWithErrorLabelComponent(
            dialog.getTxtAbmeldedatum(), dialog.getErrLblAbmeldedatum());
    this.bemerkungenWithErrorLabel =
        new TextFieldWithErrorLabelComponent(
            dialog.getTxtBemerkungen(), dialog.getErrLblBemerkungen());
  }

  // Semester
  public void setErrorLabelSemesterVisible(String errorMessage) {
    spinnerSemesterWithErrorLabel.setErrorLabelVisible(true);
    spinnerSemesterWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelSemesterInvisible() {
    spinnerSemesterWithErrorLabel.setErrorLabelVisible(false);
  }

  public void addSpinnerSemesterChangeListener(ChangeListener changeListenerDelegate) {
    spinnerSemesterWithErrorLabel.addChangeListener(changeListenerDelegate);
  }

  public void setSpinnerSemesterValues(List<Semester> semesterList) {
    spinnerSemesterWithErrorLabel.setValues(semesterList);
  }

  public Semester getSpinnerSemesterValue() {
    return spinnerSemesterWithErrorLabel.getValue();
  }

  public void setSpinnerSemesterValue(Semester value) {
    spinnerSemesterWithErrorLabel.setValue(value);
  }

  public void setSpinnerSemesterEnabled(boolean enabled) {
    spinnerSemesterWithErrorLabel.setEnabled(enabled);
  }

  // Wochentag
  public void setErrorLabelWochentagVisible(String errorMessage) {
    wochentagComboBoxWithErrorLabel.setErrorLabelVisible(true);
    wochentagComboBoxWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelWochentagInvisible() {
    wochentagComboBoxWithErrorLabel.setErrorLabelVisible(false);
  }

  public void addComboBoxWochentagActionListener(ActionListener actionListener) {
    wochentagComboBoxWithErrorLabel.addActionListener(actionListener);
  }

  public void setComboBoxWochentagValues(Wochentag[] wochentage) {
    wochentagComboBoxWithErrorLabel.setValues(wochentage);
  }

  public Wochentag getComboBoxWochentagSelectedItem() {
    return wochentagComboBoxWithErrorLabel.getSelectedItem();
  }

  public void setComboBoxWochentagSelectedItem(Wochentag wochentag) {
    wochentagComboBoxWithErrorLabel.setSelectedItem(wochentag);
  }

  public void setComboBoxWochentagEnabled(boolean enabled) {
    wochentagComboBoxWithErrorLabel.setEnabled(enabled);
  }

  // ZeitBeginn
  public void setErrorLabelZeitBeginnVisible(String errorMessage) {
    zeitBeginnWithErrorLabel.setErrorLabelVisible(true);
    zeitBeginnWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelZeitBeginnInvisible() {
    zeitBeginnWithErrorLabel.setErrorLabelVisible(false);
    zeitBeginnWithErrorLabel.setToolTipText(null);
  }

  public void addTxtZeitBeginnActionListener(ActionListener actionListener) {
    zeitBeginnWithErrorLabel.addActionListener(actionListener);
  }

  public void addTxtZeitBeginnFocusListener(FocusListener focusListener) {
    zeitBeginnWithErrorLabel.addFocusListener(focusListener);
  }

  public String getTxtZeitBeginnText() {
    return zeitBeginnWithErrorLabel.getText();
  }

  public void setTxtZeitBeginnText(String text) {
    zeitBeginnWithErrorLabel.setText(text);
  }

  public void setTxtZeitBeginnEnabled(boolean enabled) {
    zeitBeginnWithErrorLabel.setEnabled(enabled);
  }

  // Lehrkraft
  public void setErrorLabelLehrkraftVisible(String errorMessage) {
    lehrkraftComboBoxWithErrorLabel.setErrorLabelVisible(true);
    lehrkraftComboBoxWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelLehrkraftInvisible() {
    lehrkraftComboBoxWithErrorLabel.setErrorLabelVisible(false);
  }

  public void addComboBoxLehrkraftActionListener(ActionListener actionListener) {
    lehrkraftComboBoxWithErrorLabel.addActionListener(actionListener);
  }

  public void setComboBoxLehrkraftValues(List<Mitarbeiter> lehrkraefte) {
    lehrkraftComboBoxWithErrorLabel.setValues(lehrkraefte.toArray(new Mitarbeiter[0]));
  }

  public Mitarbeiter getComboBoxLehrkraftSelectedItem() {
    return lehrkraftComboBoxWithErrorLabel.getSelectedItem();
  }

  public void setComboBoxLehrkraftSelectedItem(Mitarbeiter lehrkraft) {
    lehrkraftComboBoxWithErrorLabel.setSelectedItem(lehrkraft);
  }

  public void setComboBoxLehrkraftEnabled(boolean enabled) {
    lehrkraftComboBoxWithErrorLabel.setEnabled(enabled);
  }

  // Anmeldedatum
  public void setErrorLabelAnmeldedatumVisible(String errorMessage) {
    anmeldedatumWithErrorLabel.setErrorLabelVisible(true);
    anmeldedatumWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelAnmeldedatumInvisible() {
    anmeldedatumWithErrorLabel.setErrorLabelVisible(false);
    anmeldedatumWithErrorLabel.setToolTipText(null);
  }

  public void addTxtAnmeldedatumActionListener(ActionListener actionListener) {
    anmeldedatumWithErrorLabel.addActionListener(actionListener);
  }

  public void addTxtAnmeldedatumFocusListener(FocusListener focusListener) {
    anmeldedatumWithErrorLabel.addFocusListener(focusListener);
  }

  public String getTxtAnmeldedatumText() {
    return anmeldedatumWithErrorLabel.getText();
  }

  public void setTxtAnmeldedatumText(String text) {
    anmeldedatumWithErrorLabel.setText(text);
  }

  // Abmeldedatum
  public void setErrorLabelAbmeldedatumVisible(String errorMessage) {
    abmeldedatumWithErrorLabel.setErrorLabelVisible(true);
    abmeldedatumWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelAbmeldedatumInvisible() {
    abmeldedatumWithErrorLabel.setErrorLabelVisible(false);
    abmeldedatumWithErrorLabel.setToolTipText(null);
  }

  public void addTxtAbmeldedatumActionListener(ActionListener actionListener) {
    abmeldedatumWithErrorLabel.addActionListener(actionListener);
  }

  public void addTxtAbmeldedatumFocusListener(FocusListener focusListener) {
    abmeldedatumWithErrorLabel.addFocusListener(focusListener);
  }

  public String getTxtAbmeldedatumText() {
    return abmeldedatumWithErrorLabel.getText();
  }

  public void setTxtAbmeldedatumText(String text) {
    abmeldedatumWithErrorLabel.setText(text);
  }

  // Bemerkungen
  public void setErrorLabelBemerkungenVisible(String errorMessage) {
    bemerkungenWithErrorLabel.setErrorLabelVisible(true);
    bemerkungenWithErrorLabel.setErrorLabelText(errorMessage);
  }

  public void setErrorLabelBemerkungenInvisible() {
    bemerkungenWithErrorLabel.setErrorLabelVisible(false);
    bemerkungenWithErrorLabel.setToolTipText(null);
  }

  public void addTxtBemerkungenActionListener(ActionListener actionListener) {
    bemerkungenWithErrorLabel.addActionListener(actionListener);
  }

  public void addTxtBemerkungenFocusListener(FocusListener focusListener) {
    bemerkungenWithErrorLabel.addFocusListener(focusListener);
  }

  public String getTxtBemerkungenText() {
    return bemerkungenWithErrorLabel.getText();
  }

  public void setTxtBemerkungenText(String text) {
    bemerkungenWithErrorLabel.setText(text);
  }
}
