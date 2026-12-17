package ch.metzenthin.svm.ui.components;

import java.awt.Color;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerListModel;
import javax.swing.SpinnerModel;
import javax.swing.event.ChangeListener;

/**
 * @author Hans Stamm
 */
public class SpinnerWithErrorLabelComponent<T> {

  private final JSpinner spinner;
  private final JLabel errorLabel;

  public SpinnerWithErrorLabelComponent(JSpinner spinner, JLabel errorLabel) {
    this.spinner = spinner;
    this.errorLabel = errorLabel;
    initializeErrorLabel();
  }

  private void initializeErrorLabel() {
    errorLabel.setVisible(false);
    errorLabel.setForeground(Color.RED);
  }

  public void addChangeListener(ChangeListener changeListener) {
    spinner.addChangeListener(changeListener);
  }

  public void setValues(List<T> values) {
    SpinnerModel spinnerModel = new SpinnerListModel(values);
    spinner.setModel(spinnerModel);
  }

  @SuppressWarnings("unchecked")
  public T getValue() {
    return (T) spinner.getValue();
  }

  public void setValue(T value) {
    spinner.setValue(value);
  }

  public void setErrorLabelText(String errorLabelText) {
    errorLabel.setText(errorLabelText);
  }

  public void setErrorLabelVisible(boolean visible) {
    errorLabel.setVisible(visible);
  }

  public void setEnabled(boolean enabled) {
    spinner.setEnabled(enabled);
    if (!enabled) {
      setErrorLabelVisible(false);
    }
  }
}
