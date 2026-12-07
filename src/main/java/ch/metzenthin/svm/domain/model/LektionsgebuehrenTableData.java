package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.persistence.entities.Lektionsgebuehren;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Martin Schraner
 */
public class LektionsgebuehrenTableData extends AbstractTableData<Lektionsgebuehren> {

  private static final Field[] COLUMNS = {
    Field.LEKTIONSLAENGE,
    Field.BETRAG_1_KIND,
    Field.BETRAG_2_KINDER,
    Field.BETRAG_3_KINDER,
    Field.BETRAG_4_KINDER,
    Field.BETRAG_5_KINDER,
    Field.BETRAG_6_KINDER
  };

  public LektionsgebuehrenTableData(List<Lektionsgebuehren> lektionsgebuehrenList) {
    super(COLUMNS, lektionsgebuehrenList);
  }

  public Object getValueAt(int rowIndex, int columnIndex) {
    Lektionsgebuehren lektionsgebuehren = data.get(rowIndex);
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case LEKTIONSLAENGE -> value = lektionsgebuehren.getLektionslaenge();
      case BETRAG_1_KIND -> value = lektionsgebuehren.getBetrag1Kind();
      case BETRAG_2_KINDER -> value = lektionsgebuehren.getBetrag2Kinder();
      case BETRAG_3_KINDER -> value = lektionsgebuehren.getBetrag3Kinder();
      case BETRAG_4_KINDER -> value = lektionsgebuehren.getBetrag4Kinder();
      case BETRAG_5_KINDER -> value = lektionsgebuehren.getBetrag5Kinder();
      case BETRAG_6_KINDER -> value = lektionsgebuehren.getBetrag6Kinder();
      default -> {
        // Nothing to do
      }
    }
    return value;
  }

  public Class<?> getColumnClass(int columnIndex) {
    return switch (getFieldByColumnIndex(columnIndex)) {
      case LEKTIONSLAENGE -> Integer.class;
      case BETRAG_1_KIND,
          BETRAG_2_KINDER,
          BETRAG_3_KINDER,
          BETRAG_4_KINDER,
          BETRAG_5_KINDER,
          BETRAG_6_KINDER ->
          BigDecimal.class;
      default -> String.class;
    };
  }

  @Override
  public List<SortKey> getSortKeys() {
    return List.of(
        new RowSorter.SortKey(getColumnIndexOfField(Field.LEKTIONSLAENGE), SortOrder.ASCENDING));
  }

  @Override
  public Map<Integer, Comparator<?>> getComparatorsByColumnIndex() {
    return Map.of();
  }
}
