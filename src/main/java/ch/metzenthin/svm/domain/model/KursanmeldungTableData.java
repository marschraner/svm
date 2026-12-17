package ch.metzenthin.svm.domain.model;

import static ch.metzenthin.svm.common.utils.Converter.asString;

import ch.metzenthin.svm.common.datatypes.Field;
import ch.metzenthin.svm.persistence.entities.Kurs;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import java.util.List;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;

/**
 * @author Hans Stamm
 */
public class KursanmeldungTableData extends AbstractTableData<KursanmeldungAndLehrkraefte> {

  private static final Field[] COLUMNS = {
    Field.SCHULJAHR,
    Field.SEMESTER,
    Field.KURSTYP_BEZEICHNUNG,
    Field.ALTERSBEREICH,
    Field.STUFE,
    Field.TAG,
    Field.ZEIT_BEGINN,
    Field.ZEIT_ENDE,
    Field.ORT,
    Field.LEITUNG,
    Field.ANMELDEDATUM,
    Field.ABMELDEDATUM,
    Field.BEMERKUNGEN
  };

  public KursanmeldungTableData(List<KursanmeldungAndLehrkraefte> kursanmeldungen) {
    super(COLUMNS, kursanmeldungen);
  }

  public Object getValueAt(int rowIndex, int columnIndex) {
    KursanmeldungAndLehrkraefte kursanmeldung = data.get(rowIndex);
    Kurs kurs = kursanmeldung.kursanmeldung().getKurs();
    Object value = null;
    switch (getFieldByColumnIndex(columnIndex)) {
      case SCHULJAHR -> value = kurs.getSemester().getSchuljahr();
      case SEMESTER -> value = kurs.getSemester().getSemesterbezeichnung();
      case KURSTYP_BEZEICHNUNG -> value = kurs.getKurstyp().getBezeichnung();
      case ALTERSBEREICH -> value = kurs.getAltersbereich();
      case STUFE -> value = kurs.getStufe();
      case TAG -> value = kurs.getWochentag().toString();
      case ZEIT_BEGINN -> value = asString(kurs.getZeitBeginn());
      case ZEIT_ENDE -> value = asString(kurs.getZeitEnde());
      case ORT -> value = kurs.getKursort().getBezeichnung();
      case LEITUNG -> {
        StringBuilder leitung = new StringBuilder();
        for (Mitarbeiter mitarbeiter : kursanmeldung.lehrkraefte()) {
          if (!leitung.isEmpty()) {
            leitung.append(" / ");
          }
          leitung.append(mitarbeiter.getVorname()).append(" ").append(mitarbeiter.getNachname());
        }
        value = leitung.toString();
      }
      case ANMELDEDATUM ->
          value =
              (kursanmeldung.kursanmeldung().getAnmeldedatum() == null
                  ? ""
                  : asString(kursanmeldung.kursanmeldung().getAnmeldedatum()));
      case ABMELDEDATUM ->
          value =
              (kursanmeldung.kursanmeldung().getAbmeldedatum() == null
                  ? ""
                  : asString(kursanmeldung.kursanmeldung().getAbmeldedatum()));
      case BEMERKUNGEN -> value = kursanmeldung.kursanmeldung().getBemerkungen();
      default -> {
        // Nothing to do
      }
    }
    return value;
  }

  public Class<?> getColumnClass(int columnIndex) {
    return String.class;
  }

  @Override
  public List<SortKey> getSortKeys() {
    return List.of(
        new RowSorter.SortKey(getColumnIndexOfField(Field.SCHULJAHR), SortOrder.ASCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.SEMESTER), SortOrder.ASCENDING),
        new RowSorter.SortKey(
            getColumnIndexOfField(Field.KURSTYP_BEZEICHNUNG), SortOrder.ASCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.STUFE), SortOrder.ASCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.TAG), SortOrder.ASCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.ZEIT_BEGINN), SortOrder.ASCENDING),
        new RowSorter.SortKey(getColumnIndexOfField(Field.ZEIT_ENDE), SortOrder.ASCENDING));
  }
}
