package ch.metzenthin.svm.ui.control;

import ch.metzenthin.svm.common.SvmContext;
import ch.metzenthin.svm.domain.model.CreateOrUpdateKursanmeldungModel;
import ch.metzenthin.svm.domain.model.KursanmeldungAndLehrkraefte;
import ch.metzenthin.svm.domain.model.KursanmeldungListModel;
import ch.metzenthin.svm.domain.model.KursanmeldungTableData;
import ch.metzenthin.svm.domain.model.SaveSuccessfulAndEntityIdOptional;
import ch.metzenthin.svm.listener.KursanmeldungenZurueckListener;
import ch.metzenthin.svm.service.result.DeleteKursanmeldungResult;
import ch.metzenthin.svm.ui.componentmodel.TableModel;
import ch.metzenthin.svm.ui.view.KursanmeldungListView;
import java.awt.event.ActionListener;
import java.util.Optional;

/**
 * @author Martin Schraner
 */
@SuppressWarnings("DuplicatedCode")
public class KursanmeldungListController
    extends AbstractCreateOrUpdateOrDeleteListController<
        KursanmeldungListModel, KursanmeldungListView, DeleteKursanmeldungResult> {

  public KursanmeldungListController(
      SvmContext svmContext,
      KursanmeldungListModel kursanmeldungListModel,
      String title,
      KursanmeldungenZurueckListener zurueckListener) {
    super(
        svmContext,
        kursanmeldungListModel,
        createView(
            kursanmeldungListModel.getTableModel(),
            title,
            e -> zurueckListener.onKursanmeldungenZurueck()));
  }

  private static KursanmeldungListView createView(
      TableModel<KursanmeldungTableData, KursanmeldungAndLehrkraefte> tableModel,
      String title,
      ActionListener zurueckListener) {
    return new KursanmeldungListView(tableModel, title, zurueckListener);
  }

  @Override
  protected void showOnNeuDialog() {
    CreateOrUpdateKursanmeldungModel createOrUpdateKursanmeldungModel =
        model.createCreateOrUpdateModel(svmContext);
    CreateOrUpdateKursanmeldungController createOrUpdateKursanmeldungController =
        new CreateOrUpdateKursanmeldungController(
            createOrUpdateKursanmeldungModel, "Neue Kursanmeldung");
    createOrUpdateKursanmeldungController.showDialog();
    SaveSuccessfulAndEntityIdOptional saveOrUpdateSuccessfulAndKursanmeldungIdOptional =
        createOrUpdateKursanmeldungModel.getSaveSuccessfulAndKursIdOptional();
    Optional<Integer> kursanmeldungIdOptional =
        saveOrUpdateSuccessfulAndKursanmeldungIdOptional.entityIdOptional();
    if (saveOrUpdateSuccessfulAndKursanmeldungIdOptional.saveSuccessful()
        && kursanmeldungIdOptional.isPresent()) {
      // Alle Daten neu laden, da die UI-Tabelle selber nicht sortiert wird und die Sortierung durch
      // die Datenbank-Query bestimmt wird. Dadurch ist sichergestellt, dass die Sortierreihenfolge
      // der Datenbank-Query wieder stimmt.
      reloadTableData();
    }
  }

  @Override
  protected void showOnBearbeitenDialog() {
    CreateOrUpdateKursanmeldungModel createOrUpdateKursanmeldungModel =
        model.createCreateOrUpdateModel(svmContext, view.convertRowIndexToModel());
    CreateOrUpdateKursanmeldungController createOrUpdateKursanmeldungController =
        new CreateOrUpdateKursanmeldungController(
            createOrUpdateKursanmeldungModel, "Kursanmeldung bearbeiten");
    createOrUpdateKursanmeldungController.showDialog();
    SaveSuccessfulAndEntityIdOptional saveOrUpdateSuccessfulAndKursanmeldungIdOptional =
        createOrUpdateKursanmeldungModel.getSaveSuccessfulAndKursIdOptional();
    if (saveOrUpdateSuccessfulAndKursanmeldungIdOptional.saveSuccessful()
        && saveOrUpdateSuccessfulAndKursanmeldungIdOptional.entityIdOptional().isPresent()) {
      // Alle Daten neu laden, da die UI-Tabelle selber nicht sortiert wird und die Sortierung durch
      // die Datenbank-Query bestimmt wird. Dadurch ist sichergestellt, dass die Sortierreihenfolge
      // der Datenbank-Query wieder stimmt.
      reloadTableData();
    }
  }

  @Override
  protected void onLoeschenDialog() {
    int n =
        view.showYesNoDialog(
            "Soll der Eintrag aus der Datenbank gelöscht werden?",
            model.getListItemName() + " löschen");
    if (n == 0) {
      DeleteKursanmeldungResult saveDialogResult =
          model.eintragLoeschen(view.convertRowIndexToModel());
      if (!saveDialogResult.isSubmitSuccessful()) {
        view.showErrorMessageDialog(saveDialogResult.getMessage(), "Fehler");
        if (saveDialogResult.isDialogToBeClosed()) {
          reloadSelectedRow();
        }
      } else {
        if (saveDialogResult
            == DeleteKursanmeldungResult
                .LOESCHEN_ERFOLGREICH_KURSE_MIT_UNTERSCHIEDLICHER_ANZAHL_WOCHEN) {
          view.showWarningMessageDialog(
              "Die Kurse des Rechnungsempfängers haben nicht alle die gleiche Anzahl Wochen.\n"
                  + "Die Semesterrechnung muss allenfalls manuell nachbearbeitet werden.",
              "Warnung");
        }
        removeSelectedRow();
      }
    }
  }
}
