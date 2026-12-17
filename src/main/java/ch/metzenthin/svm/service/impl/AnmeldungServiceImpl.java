package ch.metzenthin.svm.service.impl;

import ch.metzenthin.svm.persistence.repository.AnmeldungRepository;
import ch.metzenthin.svm.service.AnmeldungService;
import java.util.Calendar;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Hans Stamm
 */
@Service
public class AnmeldungServiceImpl implements AnmeldungService {

  private final AnmeldungRepository anmeldungRepository;

  public AnmeldungServiceImpl(AnmeldungRepository anmeldungRepository) {
    this.anmeldungRepository = anmeldungRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean isSchuelerAngemeldetOn(int schuelerId, Calendar calendar) {
    return anmeldungRepository.countBySchuelerIdAndAnmeldedatumBeforeAndAbmeldedatumNullOrAfter(
            schuelerId, calendar)
        > 0;
  }
}
