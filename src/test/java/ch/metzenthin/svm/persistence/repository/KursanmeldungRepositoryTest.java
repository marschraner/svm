package ch.metzenthin.svm.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.metzenthin.svm.domain.model.IdAndCount;
import ch.metzenthin.svm.persistence.entities.Kursanmeldung;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

/**
 * @author Hans Stamm
 */
@DataJpaTest
@ContextConfiguration(classes = RepositoryTestConfiguration.class)
@Sql(scripts = "classpath:KursanmeldungRepositoryTest_Create.sql")
@Sql(
    scripts = "classpath:KursanmeldungRepositoryTest_Delete.sql",
    executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class KursanmeldungRepositoryTest {

  @Autowired private KursanmeldungRepository kursanmeldungRepository;

  @Test
  void testCountBySchuelerId() {
    assertEquals(1, kursanmeldungRepository.countBySchuelerId(502));
    assertEquals(2, kursanmeldungRepository.countBySchuelerId(506));
    assertEquals(0, kursanmeldungRepository.countBySchuelerId(999));
  }

  @Test
  void testCountByKursId() {
    assertEquals(1, kursanmeldungRepository.countByKursId(401));
    assertEquals(0, kursanmeldungRepository.countByKursId(402));
    assertEquals(2, kursanmeldungRepository.countByKursId(403));
    assertEquals(0, kursanmeldungRepository.countByKursId(999));
  }

  @Test
  void testCountBySchuelerIdAndSemesterIdAndAbmeldedatumNotNull() {
    assertEquals(
        1, kursanmeldungRepository.countBySchuelerIdAndSemesterIdAndAbmeldedatumNotNull(502, 101));
    assertEquals(
        0, kursanmeldungRepository.countBySchuelerIdAndSemesterIdAndAbmeldedatumNotNull(506, 102));
  }

  @Test
  void testCountKursanmeldungenBySemesterIdGroupByKursId() {
    List<IdAndCount> idAndCountList101 =
        kursanmeldungRepository.countKursanmeldungenBySemesterIdGroupByKursId(101);
    assertEquals(1, idAndCountList101.size());
    assertEquals(1, idAndCountList101.get(0).count());

    List<IdAndCount> idAndCountList102 =
        kursanmeldungRepository.countKursanmeldungenBySemesterIdGroupByKursId(102);
    assertEquals(1, idAndCountList102.size());
    assertEquals(2, idAndCountList102.get(0).count());

    assertTrue(
        kursanmeldungRepository.countKursanmeldungenBySemesterIdGroupByKursId(999).isEmpty());
  }

  @Test
  void testCountKursanmeldungenBySemesterIdAndAnmeldedatumLeDatumAndAbmeldedatumGeDatum() {
    int count;
    count =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAnmeldedatumLeDatumAndAbmeldedatumGeDatum(
                101, createCalendar("2026-01-01"));
    assertEquals(1, count);

    count =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAnmeldedatumLeDatumAndAbmeldedatumGeDatum(
                102, createCalendar("2026-01-01"));
    assertEquals(2, count);

    count =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAnmeldedatumLeDatumAndAbmeldedatumGeDatum(
                102, createCalendar("2026-04-01"));
    assertEquals(1, count);

    count =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAnmeldedatumLeDatumAndAbmeldedatumGeDatum(
                99, createCalendar("2026-01-01"));
    assertEquals(0, count);
  }

  @Test
  void
      testCountKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId() {
    List<IdAndCount> idAndCountList;
    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2025-01-01"), createCalendar("2025-01-31"));
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(502, 1), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2026-01-25"), createCalendar("2026-02-25"));
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(506, 1), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2025-12-25"), createCalendar("2026-02-25"));
    assertEquals(2, idAndCountList.size());
    assertTrue(idAndCountList.contains(new IdAndCount(504, 1)));
    assertTrue(idAndCountList.contains(new IdAndCount(506, 2)));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2025-12-25"), createCalendar("2026-01-25"));
    assertEquals(2, idAndCountList.size());
    assertTrue(idAndCountList.contains(new IdAndCount(504, 1)));
    assertTrue(idAndCountList.contains(new IdAndCount(506, 1)));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAnmeldedatumGeBeginDatumAndAnmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2026-12-25"), createCalendar("2027-01-25"));
    assertEquals(0, idAndCountList.size());
  }

  @Test
  void
      testCountKursanmeldungenByAbmeldedatumGeBeginDatumAndAbmeldedatumLeEndDatumGroupBySchuelerId() {
    List<IdAndCount> idAndCountList;
    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAbmeldedatumGeBeginDatumAndAbmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2026-01-01"), createCalendar("2026-04-30"));
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(506, 2), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAbmeldedatumGeBeginDatumAndAbmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2026-01-01"), createCalendar("2026-03-31"));
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(506, 1), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenByAbmeldedatumGeBeginDatumAndAbmeldedatumLeEndDatumGroupBySchuelerId(
                createCalendar("2026-12-25"), createCalendar("2027-01-25"));
    assertEquals(0, idAndCountList.size());
  }

  @Test
  void testCountKursanmeldungenBySchueleridAndKursId() {
    int kursanmeldungenFound;
    kursanmeldungenFound =
        kursanmeldungRepository.countKursanmeldungenBySchuelerIdAndKursId(502, 401);
    assertEquals(1, kursanmeldungenFound);

    kursanmeldungenFound =
        kursanmeldungRepository.countKursanmeldungenBySchuelerIdAndKursId(502, 403);
    assertEquals(0, kursanmeldungenFound);

    kursanmeldungenFound =
        kursanmeldungRepository.countKursanmeldungenBySchuelerIdAndKursId(504, 401);
    assertEquals(0, kursanmeldungenFound);
  }

  @Test
  void testCountKursanmeldungenBySemesterIdAndAbmeldedatumIsNullGroupBySchuelerId() {
    List<IdAndCount> idAndCountList;
    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAbmeldedatumIsNullGroupBySchuelerId(101);
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(502, 1), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAbmeldedatumIsNullGroupBySchuelerId(102);
    assertEquals(1, idAndCountList.size());
    assertEquals(new IdAndCount(504, 1), idAndCountList.get(0));

    idAndCountList =
        kursanmeldungRepository
            .countKursanmeldungenBySemesterIdAndAbmeldedatumIsNullGroupBySchuelerId(103);
    assertEquals(0, idAndCountList.size());
  }

  @Test
  void testFindByKursId() {
    List<Kursanmeldung> kursanmeldungenByKursId;
    kursanmeldungenByKursId = kursanmeldungRepository.findByKursId(401);
    assertEquals(1, kursanmeldungenByKursId.size());

    kursanmeldungenByKursId = kursanmeldungRepository.findByKursId(403);
    assertEquals(2, kursanmeldungenByKursId.size());

    kursanmeldungenByKursId = kursanmeldungRepository.findByKursId(999);
    assertEquals(0, kursanmeldungenByKursId.size());
  }

  @Test
  void testFindBySchuelerId() {
    List<Kursanmeldung> kursanmeldungenByKursId;
    kursanmeldungenByKursId = kursanmeldungRepository.findBySchuelerId(502);
    assertEquals(1, kursanmeldungenByKursId.size());

    kursanmeldungenByKursId = kursanmeldungRepository.findBySchuelerId(506);
    assertEquals(2, kursanmeldungenByKursId.size());

    kursanmeldungenByKursId = kursanmeldungRepository.findBySchuelerId(999);
    assertEquals(0, kursanmeldungenByKursId.size());
  }

  @Test
  void testFindBySchueleridAndKursId() {
    Optional<Kursanmeldung> kursanmeldungOptional;
    kursanmeldungOptional = kursanmeldungRepository.findBySchuelerIdAndKursId(502, 401);
    assertTrue(kursanmeldungOptional.isPresent());

    kursanmeldungOptional = kursanmeldungRepository.findBySchuelerIdAndKursId(502, 403);
    assertFalse(kursanmeldungOptional.isPresent());

    kursanmeldungOptional = kursanmeldungRepository.findBySchuelerIdAndKursId(504, 401);
    assertFalse(kursanmeldungOptional.isPresent());
  }

  @Test
  void testFindBySchuelerIdAndSemesterId() {
    List<Kursanmeldung> kursanmeldungenBySchuelerIdAndSemesterId =
        kursanmeldungRepository.findBySchuelerIdAndSemesterId(502, 101);
    assertEquals(1, kursanmeldungenBySchuelerIdAndSemesterId.size());
    assertEquals(502, kursanmeldungenBySchuelerIdAndSemesterId.get(0).getSchueler().getPersonId());
    assertEquals(
        101,
        kursanmeldungenBySchuelerIdAndSemesterId.get(0).getKurs().getSemester().getSemesterId());

    kursanmeldungenBySchuelerIdAndSemesterId =
        kursanmeldungRepository.findBySchuelerIdAndSemesterId(503, 101);
    assertTrue(kursanmeldungenBySchuelerIdAndSemesterId.isEmpty());
  }

  @Test
  void testFindBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId() {
    List<Kursanmeldung> kursanmeldungen;
    kursanmeldungen =
        kursanmeldungRepository.findBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId(101, 501);
    assertEquals(1, kursanmeldungen.size());

    kursanmeldungen =
        kursanmeldungRepository.findBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId(102, 503);
    assertEquals(1, kursanmeldungen.size());

    kursanmeldungen =
        kursanmeldungRepository.findBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId(102, 505);
    assertEquals(1, kursanmeldungen.size());

    kursanmeldungen =
        kursanmeldungRepository.findBySemesterIdAndRechnungsempfaengerIdOrderBySchuelerId(102, 501);
    assertEquals(0, kursanmeldungen.size());
  }

  @Test
  void testDeleteByKursId() {
    List<Kursanmeldung> kursanmeldungen = kursanmeldungRepository.findByKursId(401);
    assertFalse(kursanmeldungen.isEmpty());
    kursanmeldungRepository.deleteByKursId(401);
    kursanmeldungen = kursanmeldungRepository.findByKursId(401);
    assertTrue(kursanmeldungen.isEmpty());
  }

  @Test
  void testDeleteBySchuelerIdAndKursId() {
    Optional<Kursanmeldung> kursanmeldungOptional =
        kursanmeldungRepository.findBySchuelerIdAndKursId(502, 401);
    assertFalse(kursanmeldungOptional.isEmpty());
    kursanmeldungRepository.deleteBySchuelerIdAndKursId(502, 401);
    kursanmeldungOptional = kursanmeldungRepository.findBySchuelerIdAndKursId(502, 401);
    assertTrue(kursanmeldungOptional.isEmpty());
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
}
