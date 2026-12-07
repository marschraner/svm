package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.common.datatypes.Field;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Martin Schraner
 */
public class MaerchenTableData extends AbstractTableData<MaerchenAndNumberOfMaercheneinteilungen> {

  private static final Field[] COLUMNS = {
    Field.SCHULJAHR, Field.BEZEICHNUNG, Field.ANZAHL_VORSTELLUNGEN, Field.ANZAHL_KINDER
  };

  public MaerchenTableData(
      List<MaerchenAndNumberOfMaercheneinteilungen> maerchenAndNumberOfMaercheneinteilungenList) {
    super(COLUMNS, maerchenAndNumberOfMaercheneinteilungenList);
  }

  public Object getValueAt(int rowIndex, int columnIndex) {
    MaerchenAndNumberOfMaercheneinteilungen maerchenAndNumberOfMaercheneinteilungen =
        data.get(rowIndex);
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case SCHULJAHR -> value = maerchenAndNumberOfMaercheneinteilungen.maerchen().getSchuljahr();
      case BEZEICHNUNG ->
          value = maerchenAndNumberOfMaercheneinteilungen.maerchen().getBezeichnung();
      case ANZAHL_VORSTELLUNGEN ->
          value = maerchenAndNumberOfMaercheneinteilungen.maerchen().getAnzahlVorstellungen();
      case ANZAHL_KINDER ->
          value = maerchenAndNumberOfMaercheneinteilungen.numberOfMaercheneinteilungen();
      default -> {
        // Nothing to do
      }
    }
    return value;
  }

  public Class<?> getColumnClass(int columnIndex) {
    return switch (getFieldByColumnIndex(columnIndex)) {
      case ANZAHL_VORSTELLUNGEN, ANZAHL_KINDER -> Integer.class;
      default -> String.class;
    };
  }

  @Override
  public List<SortKey> getSortKeys() {
    return List.of(
        new RowSorter.SortKey(getColumnIndexOfField(Field.SCHULJAHR), SortOrder.DESCENDING));
  }

  @Override
  public Map<Integer, Comparator<?>> getComparatorsByColumnIndex() {
    return Map.of();
  }
}
