package ch.metzenthin.svm.common.utils;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;
import static org.junit.jupiter.api.Assertions.*;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * @author Hans Stamm
 */
class StringGermanTextOrderTest {

  @Test
  void test() {
    List<String> strings = List.of("a", "A", "Ä", "a", "ä", "A", "ä", "Ä");
    List<String> inputStrings;
    inputStrings = new ArrayList<>(strings);
    inputStrings.sort(null);
    System.out.println("Default:                  " + inputStrings);
    for (int i = 0; i < inputStrings.size(); i++) {
      if (i < 2) {
        assertEquals("A", inputStrings.get(i));
      } else if (i < 4) {
        assertEquals("a", inputStrings.get(i));
      } else if (i < 6) {
        assertEquals("Ä", inputStrings.get(i));
      } else if (i < 8) {
        assertEquals("ä", inputStrings.get(i));
      }
    }

    inputStrings = new ArrayList<>(strings);
    Collator collatorGerman = Collator.getInstance(Locale.GERMAN);
    inputStrings.sort(collatorGerman);
    System.out.println("Locale.GERMAN:            " + inputStrings);
    for (int i = 0; i < inputStrings.size(); i++) {
      if (i < 2) {
        assertEquals("a", inputStrings.get(i));
      } else if (i < 4) {
        assertEquals("A", inputStrings.get(i));
      } else if (i < 6) {
        assertEquals("ä", inputStrings.get(i));
      } else if (i < 8) {
        assertEquals("Ä", inputStrings.get(i));
      }
    }

    inputStrings = new ArrayList<>(strings);
    inputStrings.sort(GERMAN_TEXT_ORDER_COMPARATOR);
    System.out.println("Locale.GERMAN, SECONDARY: " + inputStrings);
    for (int i = 0; i < inputStrings.size(); i++) {
      if (i < 4) {
        assertTrue("a".equals(inputStrings.get(i)) || "A".equals(inputStrings.get(i)));
      } else if (i < 8) {
        assertTrue("ä".equals(inputStrings.get(i)) || "Ä".equals(inputStrings.get(i)));
      }
    }
  }
}
