package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.common.SvmContext;
import ch.metzenthin.svm.persistence.entities.Schueler;
import ch.metzenthin.svm.service.KursanmeldungService;
import ch.metzenthin.svm.service.result.DeleteKursanmeldungResult;
import ch.metzenthin.svm.ui.componentmodel.TableModel;
import jakarta.persistence.OptimisticLockException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.OptimisticLockingFailureException;

/**
 * @author Martin Schraner
 */
public class KursanmeldungListModel
    extends AbstractCreateOrUpdateOrDeleteListModel<
        KursanmeldungAndLehrkraefte,
        TableModel<KursanmeldungTableData, KursanmeldungAndLehrkraefte>,
        DeleteKursanmeldungResult> {

  private final Schueler schueler;
  private final KursanmeldungService kursanmeldungService;

  public KursanmeldungListModel(Schueler schueler, KursanmeldungService kursanmeldungService) {
    super(createTableModel(schueler, kursanmeldungService));
    this.schueler = schueler;
    this.kursanmeldungService = kursanmeldungService;
  }

  private static TableModel<KursanmeldungTableData, KursanmeldungAndLehrkraefte> createTableModel(
      Schueler schueler, KursanmeldungService kursanmeldungService) {
    List<KursanmeldungAndLehrkraefte> kursanmeldungen =
        kursanmeldungService.findKursanmeldungenAndLehrkraefteBySchuelerId(schueler.getPersonId());
    KursanmeldungTableData kursanmeldungTableData = new KursanmeldungTableData(kursanmeldungen);
    return new TableModel<>(kursanmeldungTableData, true);
  }

  @Override
  public CreateOrUpdateKursanmeldungModel createCreateOrUpdateModel(SvmContext svmContext) {
    return svmContext
        .getModelFactory()
        .createCreateOrUpdateKursanmeldungModel(schueler, Optional.empty());
  }

  @Override
  public CreateOrUpdateKursanmeldungModel createCreateOrUpdateModel(
      SvmContext svmContext, int indexKursanmeldungToBeUpdated) {
    KursanmeldungAndLehrkraefte kursanmeldungToBeUpdated =
        getSelectedRow(indexKursanmeldungToBeUpdated);
    return svmContext
        .getModelFactory()
        .createCreateOrUpdateKursanmeldungModel(
            schueler, Optional.of(kursanmeldungToBeUpdated.kursanmeldung()));
  }

  @Override
  public DeleteKursanmeldungResult eintragLoeschen(int indexKursanmeldungToBeDeleted) {
    KursanmeldungAndLehrkraefte kursanmeldungToBeDeleted =
        getSelectedRow(indexKursanmeldungToBeDeleted);
    DeleteKursanmeldungResult deleteKursanmeldungResult;
    try {
      deleteKursanmeldungResult =
          kursanmeldungService.deleteKursanmeldung(kursanmeldungToBeDeleted.kursanmeldung());
    } catch (OptimisticLockException | OptimisticLockingFailureException e) {
      deleteKursanmeldungResult =
          DeleteKursanmeldungResult.KURSANMELDUNG_DURCH_ANDEREN_BENUTZER_VERAENDERT;
    }
    return deleteKursanmeldungResult;
  }

  @Override
  public void reloadData() {
    List<KursanmeldungAndLehrkraefte> kursanmeldungen =
        kursanmeldungService.findKursanmeldungenAndLehrkraefteBySchuelerId(schueler.getPersonId());
    tableModel.setData(kursanmeldungen);
  }

  @Override
  protected Optional<KursanmeldungAndLehrkraefte> loadObjectFromDatabase(int kursId) {
    return kursanmeldungService.findKursanmeldungBySchuelerIdAndKursId(
        schueler.getPersonId(), kursId);
  }

  @Override
  protected Optional<KursanmeldungAndLehrkraefte> reloadObjectFromDatabase(
      KursanmeldungAndLehrkraefte kursanmeldungAndLehrkraefte) {
    return kursanmeldungService.findKursanmeldungBySchuelerIdAndKursId(
        schueler.getPersonId(), kursanmeldungAndLehrkraefte.kursanmeldung().getKurs().getKursId());
  }

  @Override
  public String getListItemName() {
    return "Kursanmeldung";
  }
}
