package ch.metzenthin.svm.domain.model;

import ch.metzenthin.svm.persistence.entities.Kursanmeldung;
import ch.metzenthin.svm.persistence.entities.Mitarbeiter;
import java.util.List;

public record KursanmeldungAndLehrkraefte(
    Kursanmeldung kursanmeldung, List<Mitarbeiter> lehrkraefte) {}
