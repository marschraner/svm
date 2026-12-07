package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.common.datatypes.Semesterbezeichnung;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Martin Schraner
 */
public class SemesterTableData extends AbstractTableData<SemesterAndNumberOfKurse> {

  private static final Field[] COLUMNS = {
    Field.SCHULJAHR,
    Field.SEMESTERBEZEICHNUNG,
    Field.SEMESTERBEGINN,
    Field.SEMESTERENDE,
    Field.FERIENBEGINN1,
    Field.FERIENENDE1,
    Field.FERIENBEGINN2,
    Field.FERIENENDE2,
    Field.ANZAHL_SCHULWOCHEN,
    Field.ANZAHL_KURSE
  };

  public SemesterTableData(List<SemesterAndNumberOfKurse> semestersAndNumberOfKurses) {
    super(COLUMNS, semestersAndNumberOfKurses);
  }

  public Object getValueAt(int rowIndex, int columnIndex) {
    SemesterAndNumberOfKurse semesterAndNumberOfKurse = data.get(rowIndex);
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case SCHULJAHR -> value = semesterAndNumberOfKurse.semester().getSchuljahr();
      case SEMESTERBEZEICHNUNG ->
          value = semesterAndNumberOfKurse.semester().getSemesterbezeichnung();
      case SEMESTERBEGINN -> value = semesterAndNumberOfKurse.semester().getSemesterbeginn();
      case SEMESTERENDE -> value = semesterAndNumberOfKurse.semester().getSemesterende();
      case FERIENBEGINN1 -> value = semesterAndNumberOfKurse.semester().getFerienbeginn1();
      case FERIENENDE1 -> value = semesterAndNumberOfKurse.semester().getFerienende1();
      case FERIENBEGINN2 -> value = semesterAndNumberOfKurse.semester().getFerienbeginn2();
      case FERIENENDE2 -> value = semesterAndNumberOfKurse.semester().getFerienende2();
      case ANZAHL_SCHULWOCHEN -> value = semesterAndNumberOfKurse.semester().getAnzahlSchulwochen();
      case ANZAHL_KURSE -> value = semesterAndNumberOfKurse.numberOfKurse();
      default -> {
        // Nothing to do
      }
    }
    return value;
  }

  public Class<?> getColumnClass(int columnIndex) {
    return switch (getFieldByColumnIndex(columnIndex)) {
      case SEMESTERBEGINN, SEMESTERENDE, FERIENBEGINN1, FERIENENDE1, FERIENBEGINN2, FERIENENDE2 ->
          Calendar.class;
      case ANZAHL_SCHULWOCHEN, ANZAHL_KURSE -> Integer.class;
      case SEMESTERBEZEICHNUNG -> Semesterbezeichnung.class;
      default -> String.class;
    };
  }

  @Override
  public List<SortKey> getSortKeys() {
    return List.of(
        new RowSorter.SortKey(getColumnIndexOfField(Field.SEMESTERBEGINN), SortOrder.DESCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.SEMESTERENDE), SortOrder.DESCENDING));
  }

  @Override
  public Map<Integer, Comparator<?>> getComparatorsByColumnIndex() {
    return Map.of();
  }
}
