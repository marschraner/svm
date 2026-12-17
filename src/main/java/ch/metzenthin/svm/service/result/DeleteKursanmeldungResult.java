package ch.metzenthin.svm.service.result;

/**
 * @author Hans Stamm
 */
public enum DeleteKursanmeldungResult implements SubmitDialogResult {
  KURSANMELDUNG_DURCH_ANDEREN_BENUTZER_VERAENDERT(
      "Die Kursanmeldung kann nicht gelöscht werden, da der Eintrag unterdessen durch\n"
          + "einen anderen Benutzer verändert oder gelöscht wurde.",
      false,
      true),
  LOESCHEN_ERFOLGREICH_KURSE_MIT_GLEICHER_ANZAHL_WOCHEN(
      "Löschen erfolgreich, Kurse mit gleicher Anzahl Wochen.", true, true),
  LOESCHEN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN(
      "Löschen erfolgreich, Kurse mit unterschiedlicher Anzahl Wochen.", true, true);

  private final String message;
  private final boolean deleteSuccessful;
  private final boolean dialogToBeClosed;

  DeleteKursanmeldungResult(String message, boolean deleteSuccessful, boolean dialogToBeClosed) {
    this.message = message;
    this.deleteSuccessful = deleteSuccessful;
    this.dialogToBeClosed = dialogToBeClosed;
  }

  @Override
  public String getMessage() {
    return message;
  }

  @Override
  public boolean isSubmitSuccessful() {
    return deleteSuccessful;
  }

  @Override
  public boolean isDialogToBeClosed() {
    return dialogToBeClosed;
  }
}
