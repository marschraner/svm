package ch.metzenthin.svm.domain.comparators;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;

import ch.metzenthin.svm.persistence.entities.Person;
import java.util.Comparator;

/**
 * @author Martin Schraner
 */
public record PersonComparator(Person person) {

  private static int compare(Person person1, Person person2) {
    int result = GERMAN_TEXT_ORDER_COMPARATOR.compare(person1.getNachname(), person2.getNachname());
    if (result == 0) {
      result = GERMAN_TEXT_ORDER_COMPARATOR.compare(person1.getVorname(), person2.getVorname());
      if (result == 0 && person1.getAdresse() != null && person2.getAdresse() != null) {
        result =
            GERMAN_TEXT_ORDER_COMPARATOR.compare(
                person1.getAdresse().getOrt(), person2.getAdresse().getOrt());
        if (result == 0
            && person1.getAdresse().getStrasse() != null
            && person2.getAdresse().getStrasse() != null) {
          result =
              GERMAN_TEXT_ORDER_COMPARATOR.compare(
                  person1.getAdresse().getStrasse(), person2.getAdresse().getStrasse());
        }
      }
    }
    return result;
  }

  public static final Comparator<Person> PERSON_COMPARATOR =
      Comparator.nullsFirst(PersonComparator::compare);
}
