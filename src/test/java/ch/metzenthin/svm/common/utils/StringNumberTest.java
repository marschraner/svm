package ch.metzenthin.svm.common.utils;

import static ch.metzenthin.svm.common.utils.StringNumber.STRING_NUMBER_GERMAN_TEXT_ORDER_COMPARATOR;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * @author Martin Schraner
 */
class StringNumberTest {

  @Test
  void testCompare() {
    List<String> strings =
        Arrays.asList(
            "2. Klasse",
            "Tanztaube 3",
            "Schulkind 10",
            "Schulkind 2",
            "1./2. Klasse",
            "Tanztaube 7",
            "Aschenputtel",
            "10. Klasse",
            "Vorkindergarten",
            "1. Klasse");
    strings.sort(STRING_NUMBER_GERMAN_TEXT_ORDER_COMPARATOR);

    List<String> stringsOrderedExpected =
        Arrays.asList(
            "Aschenputtel",
            "Schulkind 2",
            "Schulkind 10",
            "Tanztaube 3",
            "Tanztaube 7",
            "Vorkindergarten",
            "1. Klasse",
            "1./2. Klasse",
            "2. Klasse",
            "10. Klasse");
    for (int i = 0; i < strings.size(); i++) {
      assertEquals(strings.get(i), stringsOrderedExpected.get(i));
    }
  }
}
