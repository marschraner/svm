package ch.metzenthin.svm.domain.model;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.persistence.entities.Kursort;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Martin Schraner
 */
public class KursortTableData extends AbstractTableData<Kursort> {

  private static final Field[] COLUMNS = {Field.BEZEICHNUNG, Field.SELEKTIERBAR};

  public KursortTableData(List<Kursort> kursortList) {
    super(COLUMNS, kursortList);
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    Kursort kursort = data.get(rowIndex);
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case BEZEICHNUNG -> value = kursort.getBezeichnung();
      case SELEKTIERBAR -> value = (kursort.isSelektierbar()) ? "ja" : "nein";
      default -> {
        // Nothing to do
      }
    }
    return value;
  }

  @Override
  public Class<?> getColumnClass(int columnIndex) {
    return String.class;
  }

  @Override
  public List<SortKey> getSortKeys() {
    return List.of(
        new RowSorter.SortKey(getColumnIndexOfField(Field.BEZEICHNUNG), SortOrder.ASCENDING));
  }

  @Override
  public Map<Integer, Comparator<?>> getComparatorsByColumnIndex() {
    return Map.of(getColumnIndexOfField(Field.BEZEICHNUNG), GERMAN_TEXT_ORDER_COMPARATOR);
  }
}
