package ch.metzenthin.svm.common.utils;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;

import java.util.Comparator;

/**
 * Für Strings, bei denen Zahlen numerisch sortiert werden sollen.
 *
 * @author Martin Schraner
 */
public record StringNumber(String stringNumber) implements Comparable<StringNumber> {

  private static int compareStrings(String string1, String string2) {

    // Zerlegung mit ein oder mehreren nicht Wortzeichen (d.h. weder Zahl noch Buchstabe) als
    // Trenner
    String[] spl1 = string1.split("(\\W)+");
    String[] spl2 = string2.split("(\\W)+");

    // Wort weiser Vergleich
    int i = 0;
    while (i < spl1.length && i < spl2.length) {
      String ws1 = spl1[i];
      String ws2 = spl2[i];
      int res;
      if (isInt(ws1) && isInt(ws2)) {
        // Zahlen vergleichen, wenn möglich
        res = asInt(ws1) - asInt(ws2);
      } else if (isInt(ws1)) {
        // Zahlen sollen nach Buchstaben stehen
        return 1;
      } else if (isInt(ws2)) {
        return -1;
      } else {
        res = GERMAN_TEXT_ORDER_COMPARATOR.compare(ws1, ws2);
      }
      if (res != 0) {
        return res;
      }
      i++;
    }
    return 0;
  }

  private static boolean isInt(String s) {
    try {
      Integer.parseInt(s);
      return true;
    } catch (NumberFormatException f) {
      return false;
    }
  }

  private static int asInt(String s) {
    return Integer.parseInt(s);
  }

  public static final Comparator<String> STRING_NUMBER_GERMAN_TEXT_ORDER_COMPARATOR =
      Comparator.nullsFirst(StringNumber::compareStrings);

  @Override
  public int compareTo(StringNumber otherStringNumber) {
    return STRING_NUMBER_GERMAN_TEXT_ORDER_COMPARATOR.compare(
        stringNumber, otherStringNumber.stringNumber());
  }

  @Override
  public String toString() {
    return stringNumber;
  }
}
