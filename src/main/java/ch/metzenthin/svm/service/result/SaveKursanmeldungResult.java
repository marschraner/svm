package ch.metzenthin.svm.service.result;

/**
 * @author Hans Stamm
 */
public enum SaveKursanmeldungResult implements SubmitDialogResult {
  SPEICHERN_ABBRECHEN_NACH_WARNUNG(
      "Speichern der Kursanmeldung wurde nach Warnung abgebrochen.", true, false),
  KURSANMELDUNG_DURCH_ANDEREN_BENUTZER_VERAENDERT(
      "Der Wert konnte nicht gespeichert werden, da der Eintrag unterdessen durch \n"
          + "einen anderen Benutzer verändert oder gelöscht wurde.",
      false,
      true),
  SCHUELER_DURCH_ANDEREN_BENUTZER_GELOESCHT(
      "Die Kursanmeldung konnte nicht gespeichert werden, da der Schüler \n "
          + "unterdessen durch einen anderen Benutzer gelöscht wurde.",
      false,
      true),
  SCHUELER_ABGEMELDET(
      "Die Kursanmeldung konnte nicht gespeichert werden, da der Schüler \n "
          + "unterdessen vom Kindertheater abgemeldet wurde.",
      false,
      true),
  KURS_DURCH_ANDEREN_BENUTZER_GELOESCHT(
      "Die Kursanmeldung konnte nicht gespeichert werden, da der Kurs \n "
          + "unterdessen durch einen anderen Benutzer gelöscht wurde.",
      false,
      true),
  KURS_EXISTIERT_NICHT("Kurs existiert nicht.", false, false),
  KURS_BEREITS_ERFASST("Kurs bereits erfasst.", false, false),
  SPEICHERN_ERFOLGREICH_KURSE_MIT_GLEICHER_ANZAHL_WOCHEN(
      "Kursanmeldung wurde erfolgreich gespeichert, Kurse mit gleicher Anzahl Wochen.", true, true),
  SPEICHERN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN(
      "Kursanmeldung wurde erfolgreich gespeichert, Kurse mit unterschiedlicher Anzahl Wochen.",
      true,
      true);

  private final String message;
  private final boolean saveSuccessful;
  private final boolean dialogToBeClosed;

  SaveKursanmeldungResult(String message, boolean saveSuccessful, boolean dialogToBeClosed) {
    this.message = message;
    this.saveSuccessful = saveSuccessful;
    this.dialogToBeClosed = dialogToBeClosed;
  }

  @Override
  public String getMessage() {
    return message;
  }

  @Override
  public boolean isSubmitSuccessful() {
    return saveSuccessful;
  }

  @Override
  public boolean isDialogToBeClosed() {
    return dialogToBeClosed;
  }
}
