package ch.metzenthin.svm.service;

import java.util.Calendar;

/**
 * @author Martin Schraner
 */
public interface AnmeldungService {

  boolean isSchuelerAngemeldetOn(int schuelerId, Calendar calendar);
}
