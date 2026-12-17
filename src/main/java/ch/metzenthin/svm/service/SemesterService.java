package ch.metzenthin.svm.service;

import ch.metzenthin.svm.domain.model.PreviousCurrentNextSemester;
import ch.metzenthin.svm.domain.model.SemesterAndNumberOfKurse;
import ch.metzenthin.svm.persistence.entities.Semester;
import ch.metzenthin.svm.service.result.DeleteSemesterResult;
import ch.metzenthin.svm.service.result.SaveResultAndIdOfSavedEntity;
import ch.metzenthin.svm.service.result.SaveSemesterResult;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;

/**
 * @author Hans Stamm
 */
public interface SemesterService {

  boolean checkWhetherSemesterIsInPast(Semester semester);

  boolean checkWhetherUpdateAffectsSemesterrechnungen(
      Integer semesterId,
      Calendar semesterbeginn,
      Calendar semesterende,
      Calendar ferienbeginn1,
      Calendar ferienende1,
      Calendar ferienbeginn2,
      Calendar ferienende2);

  Optional<SemesterAndNumberOfKurse> findSemesterAndNumberOfKurseById(int semesterId);

  Optional<Semester> findNextSemester(Semester semester);

  Optional<Semester> findSemesterOneYearBefore(Semester semester);

  Optional<Semester> findPreviousSemester(Semester semester);

  Semester determineNaechstesNochNichtErfasstesSemester();

  PreviousCurrentNextSemester determinePreviousCurrentNextSemesterFor(Calendar calendar);

  PreviousCurrentNextSemester determinePreviousCurrentNextSemesterFor(
      Calendar calendar, List<Semester> semesterList);

  Optional<Semester> determineInitSemesterForSemesterSelectionComponents(
      int daysBeforeSemesterEndToShowNextSemester);

  List<Semester> findAllSemesters();

  List<SemesterAndNumberOfKurse> findAllSemesterAndNumberOfKurse();

  SaveResultAndIdOfSavedEntity<SaveSemesterResult>
      saveSemesterAndUpdateAnzahlWochenOfSemesterrechnungen(
          Semester semester, boolean updateSemesterrechnungen);

  DeleteSemesterResult deleteSemesterrechnungenAndSemester(Semester semester);
}
