package ch.metzenthin.svm.persistence.daos;

import static ch.metzenthin.svm.common.utils.SvmProperties.createSvmPropertiesFileDefault;
import static org.junit.jupiter.api.Assertions.*;

import ch.metzenthin.svm.persistence.DB;
import ch.metzenthin.svm.persistence.DBFactory;
import ch.metzenthin.svm.persistence.entities.ElternmithilfeCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Martin Schraner
 */
class ElternmithilfeCodeDaoTest {

  private final ElternmithilfeCodeDao elternmithilfeCodeDao = new ElternmithilfeCodeDao();

  private DB db;

  @BeforeEach
  void setUp() {
    createSvmPropertiesFileDefault();
    db = DBFactory.getInstance();
  }

  @AfterEach
  void tearDown() {
    db.closeSession();
  }

  @Test
  void testFindById() {
    EntityManager entityManager = db.getCurrentEntityManager();
    EntityTransaction tx = null;
    try {
      tx = entityManager.getTransaction();
      tx.begin();

      ElternmithilfeCode elternmithilfeCode = new ElternmithilfeCode("k_tes", "Kuchen", true);

      entityManager.persist(elternmithilfeCode);

      ElternmithilfeCode elternmithilfeCodeFound =
          elternmithilfeCodeDao.findById(elternmithilfeCode.getCodeId());

      assertEquals("Kuchen", elternmithilfeCodeFound.getBeschreibung());

    } finally {
      if (tx != null) {
        tx.rollback();
      }
    }
  }

  @Test
  void testSave() {
    EntityManager entityManager = db.getCurrentEntityManager();
    EntityTransaction tx = null;
    try {
      tx = entityManager.getTransaction();
      tx.begin();

      ElternmithilfeCode elternmithilfeCode = new ElternmithilfeCode("k_tes", "Kuchen", true);
      ElternmithilfeCode elternmithilfeCodeSaved = elternmithilfeCodeDao.save(elternmithilfeCode);

      entityManager.flush();

      ElternmithilfeCode elternmithilfeCodeFound =
          elternmithilfeCodeDao.findById(elternmithilfeCodeSaved.getCodeId());

      // Erzwingen, dass von DB gelesen wird
      entityManager.refresh(elternmithilfeCodeFound);

      assertEquals("Kuchen", elternmithilfeCodeFound.getBeschreibung());

    } finally {
      if (tx != null) {
        tx.rollback();
      }
    }
  }

  @Test
  void testRemove() {
    EntityManager entityManager = db.getCurrentEntityManager();
    EntityTransaction tx = null;
    try {
      tx = entityManager.getTransaction();
      tx.begin();

      ElternmithilfeCode elternmithilfeCode1 = new ElternmithilfeCode("k_tes", "Kuchen", true);
      ElternmithilfeCode elternmithilfeCode1Saved = elternmithilfeCodeDao.save(elternmithilfeCode1);
      int code1Id = elternmithilfeCode1Saved.getCodeId();

      ElternmithilfeCode elternmithilfeCode2 = new ElternmithilfeCode("f_tes", "Frisieren", true);
      ElternmithilfeCode elternmithilfeCode2Saved = elternmithilfeCodeDao.save(elternmithilfeCode2);
      int code2Id = elternmithilfeCode2Saved.getCodeId();

      entityManager.flush();

      assertNotNull(elternmithilfeCodeDao.findById(code1Id));
      assertNotNull(elternmithilfeCodeDao.findById(code2Id));

      // 1. ElternmithilfeCode löschen
      elternmithilfeCodeDao.remove(elternmithilfeCode1Saved);
      entityManager.flush();

      assertNull(elternmithilfeCodeDao.findById(code1Id));
      assertNotNull(elternmithilfeCodeDao.findById(code2Id));

      // 2. ElternmithilfeCode löschen
      elternmithilfeCodeDao.remove(elternmithilfeCode2Saved);
      entityManager.flush();

      assertNull(elternmithilfeCodeDao.findById(code2Id));
      assertNull(elternmithilfeCodeDao.findById(code2Id));

    } finally {
      if (tx != null) {
        tx.rollback();
      }
    }
  }

  @Test
  void testFindAll() {
    EntityManager entityManager = db.getCurrentEntityManager();
    EntityTransaction tx = null;
    try {
      tx = entityManager.getTransaction();
      tx.begin();

      // Codes hinzufügen
      ElternmithilfeCode elternmithilfeCode1 = new ElternmithilfeCode("kt_te", "KuchenTest", true);
      elternmithilfeCodeDao.save(elternmithilfeCode1);

      ElternmithilfeCode elternmithilfeCode2 =
          new ElternmithilfeCode("ft_te", "FrisierenTest", true);
      elternmithilfeCodeDao.save(elternmithilfeCode2);

      entityManager.flush();

      // Codes suchen
      List<ElternmithilfeCode> codesFound = elternmithilfeCodeDao.findAll();
      assertTrue(codesFound.size() >= 2);
      boolean found1 = false;
      boolean found2 = false;
      for (ElternmithilfeCode elternmithilfeCode : codesFound) {
        if (elternmithilfeCode.getBeschreibung().equals("KuchenTest")) {
          found1 = true;
        }
        if (elternmithilfeCode.getBeschreibung().equals("FrisierenTest")) {
          found2 = true;
        }
      }
      assertTrue(found1);
      assertTrue(found2);

    } finally {
      if (tx != null) {
        tx.rollback();
      }
    }
  }
}
