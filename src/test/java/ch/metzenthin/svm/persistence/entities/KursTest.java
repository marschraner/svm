package ch.metzenthin.svm.persistence.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import ch.metzenthin.svm.common.datatypes.Semesterbezeichnung;
import ch.metzenthin.svm.common.datatypes.Wochentag;
import java.sql.Time;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * @author Hans Stamm
 */
class KursTest {

  @Test
  void test() {
    Kurs kurs1 = createKurs(new Kurstyp("da", false));
    Kurs kurs2 = createKurs(new Kurstyp("dA", false));
    assertNotEquals(kurs1, kurs2);

    Set<Kurs> treeSet = new TreeSet<>(Kurs.byKey(true));
    treeSet.add(kurs1);
    treeSet.add(kurs2);
    assertEquals(2, treeSet.size());
  }

  private Kurs createKurs(Kurstyp kurstyp) {
    Kurs kurs =
        new Kurs(
            "a1",
            "st1",
            Wochentag.DONNERSTAG,
            createTime("01:00:00"),
            createTime("02:00:00"),
            "Bem1");
    kurs.setKurstyp(kurstyp);
    Kursort kursort = new Kursort("ort1", false);
    kurs.setKursort(kursort);
    Semester semester =
        new Semester(
            "2026/2027",
            Semesterbezeichnung.ERSTES_SEMESTER,
            createCalendar("2026-11-01"),
            createCalendar("2027-02-09"),
            createCalendar("2026-12-23"),
            createCalendar("2027-01-03"),
            null,
            null);
    kurs.setSemester(semester);
    return kurs;
  }

  private static Calendar createCalendar(String dateAsString) {
    DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    Date date;
    try {
      date = df.parse(dateAsString);
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    return calendar;
  }

  private static Time createTime(String timeAsString) {
    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss");
    Date date;
    try {
      date = sdf.parse(timeAsString);
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
    return new Time(date.getTime());
  }
}
