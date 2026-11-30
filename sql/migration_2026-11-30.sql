# 1. Änderung Collation für Spalten, bei denen Gross-/Kleinschreibung und Umlaute unterschieden
#    werden sollen
ALTER TABLE svm.Code MODIFY COLUMN kuerzel VARCHAR(5) COLLATE utf8_bin NOT NULL;
ALTER TABLE svm.Kursort MODIFY COLUMN bezeichnung VARCHAR(50) COLLATE utf8_bin NOT NULL;
ALTER TABLE svm.Kurstyp MODIFY COLUMN bezeichnung VARCHAR(50) COLLATE utf8_bin NOT NULL;

# 2. Hinzufügen von Unique-Constraints
ALTER TABLE svm.Lektionsgebuehren ADD CONSTRAINT unique_lektionslaenge UNIQUE (lektionslaenge);
ALTER TABLE svm.Code ADD CONSTRAINT unique_discriminator_kuerzel UNIQUE (discriminator, kuerzel);
ALTER TABLE svm.Kurstyp ADD CONSTRAINT unique_bezeichnung UNIQUE (bezeichnung);
ALTER TABLE svm.Kursort ADD CONSTRAINT unique_bezeichnung UNIQUE (bezeichnung);
ALTER TABLE svm.Semester ADD CONSTRAINT unique_schuljahr_semesterbezeichnung
    UNIQUE (schuljahr, semesterbezeichnung);
ALTER TABLE svm.Maerchen ADD CONSTRAINT unique_schuljahr_bezeichnung
    UNIQUE (schuljahr, bezeichnung);