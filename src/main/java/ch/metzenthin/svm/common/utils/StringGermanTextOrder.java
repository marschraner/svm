package ch.metzenthin.svm.common.utils;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Für Strings mit deutscher Sortierung: Gross-/Kleinschreibung ignoriert, Umlaute und Akzente
 * unterschieden (a ≠ ä, a = A)
 *
 * @author Hans Stamm
 */
public record StringGermanTextOrder(String string) implements Comparable<StringGermanTextOrder> {

  // Pro Thread ein eigener Collator: unabhängig davon, ob die Implementierung synchronisiert ist
  private static final ThreadLocal<Collator> GERMAN_SECONDARY_COLLATOR =
      ThreadLocal.withInitial(
          () -> {
            Collator collator = Collator.getInstance(Locale.GERMAN);
            collator.setStrength(Collator.SECONDARY);
            return collator;
          });

  private static int compareStrings(String a, String b) {
    return GERMAN_SECONDARY_COLLATOR.get().compare(a, b);
  }

  public static final Comparator<String> GERMAN_TEXT_ORDER_COMPARATOR =
      Comparator.nullsFirst(StringGermanTextOrder::compareStrings);

  @Override
  public int compareTo(StringGermanTextOrder otherStringNumber) {
    return GERMAN_TEXT_ORDER_COMPARATOR.compare(string, otherStringNumber.string());
  }

  @Override
  public String toString() {
    return string;
  }
}
