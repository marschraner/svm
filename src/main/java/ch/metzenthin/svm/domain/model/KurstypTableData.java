package ch.metzenthin.svm.domain.model;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.persistence.entities.Kurstyp;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Martin Schraner
 */
public class KurstypTableData extends AbstractTableData<Kurstyp> {

  private static final Field[] COLUMNS = {Field.BEZEICHNUNG, Field.SELEKTIERBAR};

  public KurstypTableData(List<Kurstyp> kurstypen) {
    super(COLUMNS, kurstypen);
  }

  @SuppressWarnings("DuplicatedCode")
  public Object getValueAt(int rowIndex, int columnIndex) {
    Kurstyp kurstyp = data.get(rowIndex);
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case BEZEICHNUNG -> value = kurstyp.getBezeichnung();
      case SELEKTIERBAR -> value = (kurstyp.isSelektierbar()) ? "ja" : "nein";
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
