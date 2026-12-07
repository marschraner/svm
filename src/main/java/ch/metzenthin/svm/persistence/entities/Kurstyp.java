package ch.metzenthin.svm.persistence.entities;

import static ch.metzenthin.svm.common.utils.StringGermanTextOrder.GERMAN_TEXT_ORDER_COMPARATOR;

import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Martin Schraner
 */
@Entity
@Table(name = "Kurstyp")
@Setter
@Getter
public class Kurstyp extends AbstractEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "kurstyp_id")
  private Integer kurstypId;

  @Column(name = "bezeichnung", nullable = false)
  private String bezeichnung;

  @Column(name = "selektierbar", nullable = false)
  private boolean selektierbar;

  public Kurstyp() {}

  public Kurstyp(String bezeichnung, boolean selektierbar) {
    this.bezeichnung = bezeichnung;
    this.selektierbar = selektierbar;
  }

  public boolean isIdenticalWith(Kurstyp otherKurstyp) {
    return otherKurstyp != null
        && ((bezeichnung == null && otherKurstyp.getBezeichnung() == null)
            || (bezeichnung != null && bezeichnung.equals(otherKurstyp.getBezeichnung())));
  }

  public void copyAttributesFrom(Kurstyp otherKurstyp) {
    this.bezeichnung = otherKurstyp.getBezeichnung();
    this.selektierbar = otherKurstyp.isSelektierbar();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Kurstyp kurstyp = (Kurstyp) o;
    return Objects.equals(bezeichnung, kurstyp.bezeichnung);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(bezeichnung);
  }

  public static Comparator<Kurstyp> byKeyWithGermanTextOrder() {
    return Comparator.comparing(Kurstyp::getBezeichnung, GERMAN_TEXT_ORDER_COMPARATOR);
  }

  public static Comparator<Kurstyp> byKey() {
    return Comparator.comparing(Kurstyp::getBezeichnung);
  }

  @Override
  public String toString() {
    if (bezeichnung.equals("alle")) {
      return "alle";
    }
    return bezeichnung;
  }
}
