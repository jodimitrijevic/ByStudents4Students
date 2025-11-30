--Tabela KategorijaInteresovanja
DROP TABLE IF EXISTS "KorisnikInteresovanja";
DROP TABLE IF EXISTS "Interesovanja";
DROP TABLE IF EXISTS "KategorijaInteresovanja";
DROP TABLE IF EXISTS "SastanakKorisnik";
DROP TABLE IF EXISTS "ZahtevSastanakKorisnik";
DROP TABLE IF EXISTS "Cet";
DROP TABLE IF EXISTS "Sastanak";
DROP TABLE IF EXISTS "Korisnik";

-- Napravi novu tabelu
CREATE TABLE "KategorijaInteresovanja" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Naziv" VARCHAR(255) NOT NULL
);

-- Ubaci podatke
INSERT INTO "KategorijaInteresovanja" ("Naziv")
VALUES 
    ('Akademska Interesovanja'),
    ('Tipovi Aktivnosti'),
    ('Stil Učenja/Druženja');


-- Tabela Interesovanja
-- Ako tabela postoji, obriši je


-- Kreiranje nove tabele
CREATE TABLE "Interesovanja" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Naziv" VARCHAR(255) NOT NULL,
    "KategorijaInteresovanjaID" INT NOT NULL,

	-- Strani ključevi
    CONSTRAINT fk_kategorija
        FOREIGN KEY ("KategorijaInteresovanjaID")
        REFERENCES "KategorijaInteresovanja" ("ID")
);

----------------------------------------------------
-- UBACIVANJE AKADEMSKIH INTERESOVANJA (FK = 1)
----------------------------------------------------
INSERT INTO "Interesovanja" ("Naziv", "KategorijaInteresovanjaID")
VALUES
    ('Matematika', 1),
    ('Informatika', 1),
    ('Fizika', 1),
    ('Hemija', 1),
    ('Ekologija', 1),
    ('Pedagogija', 1),
    ('Vaspitanje', 1),
    ('Rad Sa Decom', 1),
    ('Mašinstvo', 1),
    ('Elektrotehnika', 1),
    ('Veterina', 1),
    ('Medicina', 1),
    ('Biologija', 1),
    ('Ekonomija', 1),
    ('Menadžment', 1),
    ('Poljoprivreda', 1),
    ('Pravo', 1),
    ('Sport', 1),
    ('Fizičko Vaspitanje', 1);

----------------------------------------------------
-- UBACIVANJE TIPOVA AKTIVNOSTI (FK = 2)
----------------------------------------------------
INSERT INTO "Interesovanja" ("Naziv", "KategorijaInteresovanjaID")
VALUES
    ('Učenje', 2),
    ('Projekat', 2),
    ('Druženje', 2),
    ('Kafa', 2),
    ('Bioskop', 2),
    ('Sportska Aktivnost', 2);

----------------------------------------------------
-- UBACIVANJE STILOVA UČENJA / DRUŽENJA (FK = 3)
----------------------------------------------------
INSERT INTO "Interesovanja" ("Naziv", "KategorijaInteresovanjaID")
VALUES
    ('Mala Grupa', 3),
    ('Velika Grupa', 3),
    ('Jedan Na Jedan', 3),
    ('Online', 3),
    ('Uživo', 3);


-- Tabela Korisnik
-- Ako tabela postoji, obriši je


-- Kreiranje nove tabele
CREATE TABLE "Korisnik" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Ime" VARCHAR(255) NOT NULL,
    "Prezime" VARCHAR(255) NOT NULL,
    "Email" VARCHAR(255) NOT NULL,
    "Lozinka" VARCHAR(255) NOT NULL,
    "UniverzitetID" INT NOT NULL,
    "FakultetID" INT NOT NULL,
    "NivoStudija" VARCHAR(255) NOT NULL,
    "GodinaStudija" INT NOT NULL,
    "Pol" VARCHAR(50) NOT NULL,
    "ProfilnaSlika" VARCHAR(500),
    "BrojReporta" INT DEFAULT 0,
    "Ocena1" VARCHAR(255) NOT NULL,
    "Ocena2" VARCHAR(255) NOT NULL,
    "Ocena3" VARCHAR(255) NOT NULL,
    "Status" VARCHAR(100) NOT NULL,

    -- Strani ključevi
    CONSTRAINT fk_univerzitet
        FOREIGN KEY ("UniverzitetID")
        REFERENCES "Univerzitet" ("ID"),

    CONSTRAINT fk_fakultet
        FOREIGN KEY ("FakultetID")
        REFERENCES "Fakultet" ("ID")
);


-- Tabela KorisnikInteresovanja
-- Ako tabela postoji, obriši je


-- Kreiraj many-to-many tabelu
CREATE TABLE "KorisnikInteresovanja" (
    "KorisnikID" INT NOT NULL,
    "InteresovanjeID" INT NOT NULL,

    -- Složeni primarni ključ
    PRIMARY KEY ("KorisnikID", "InteresovanjeID"),

    -- Strani ključevi
    CONSTRAINT fk_korisnik
        FOREIGN KEY ("KorisnikID")
        REFERENCES "Korisnik" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_interesovanje
        FOREIGN KEY ("InteresovanjeID")
        REFERENCES "Interesovanja" ("ID")
        ON DELETE CASCADE
);

-- Tabela Sastanak
-- Ako tabela postoji, obriši je


-- Kreiranje tabele Sastanak
CREATE TABLE "Sastanak" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "Naziv" VARCHAR(255) NOT NULL,
    "TipAktivnostiID" INT NOT NULL,
    "Predmet" VARCHAR(100),
    "Pol" VARCHAR(50) NOT NULL,
    "VremeOd" TIME NOT NULL,
    "VremeDo" TIME NOT NULL,
    "Datum" DATE NOT NULL,
    "Lokacija" VARCHAR(255) NOT NULL,
    "BrojUcesnika" INT NOT NULL,
    "Tip" VARCHAR(100) NOT NULL,
    "KorisnikID" INT NOT NULL,

    -- Strani ključevi
    CONSTRAINT fk_korisnik
        FOREIGN KEY ("KorisnikID")
        REFERENCES "Korisnik" ("ID")
        ON DELETE CASCADE
);

-- Tabela SastanakKorisnik
-- Ako tabela postoji, obriši je


-- Kreiraj many-to-many tabelu za učesnike sastanka
CREATE TABLE "SastanakKorisnik" (
    "SastanakID" INT NOT NULL,
    "KorisnikID" INT NOT NULL,

    PRIMARY KEY ("SastanakID", "KorisnikID"),

    CONSTRAINT fk_sastanak
        FOREIGN KEY ("SastanakID")
        REFERENCES "Sastanak" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_korisnik
        FOREIGN KEY ("KorisnikID")
        REFERENCES "Korisnik" ("ID")
        ON DELETE CASCADE
);

-- Tabela ZahtevSastanakKorisnik
-- Ako tabela postoji, obriši je


-- Kreiraj many-to-many tabelu za zahteve korisnika za sastanak
CREATE TABLE "ZahtevSastanakKorisnik" (
    "SastanakID" INT NOT NULL,
    "KorisnikID" INT NOT NULL,

    PRIMARY KEY ("SastanakID", "KorisnikID"),

    CONSTRAINT fk_sastanak_zahtev
        FOREIGN KEY ("SastanakID")
        REFERENCES "Sastanak" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_korisnik_zahtev
        FOREIGN KEY ("KorisnikID")
        REFERENCES "Korisnik" ("ID")
        ON DELETE CASCADE
);

-- Tabela Čet
-- Ako tabela postoji, obriši je


-- Kreiranje tabele
CREATE TABLE "Cet" (
    "ID" INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "SastanakID" INT NOT NULL,
    "KorisnikID" INT NOT NULL,
    "Tekst" TEXT NOT NULL,
    "Vreme" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Strani ključevi
    CONSTRAINT fk_sastanak
        FOREIGN KEY ("SastanakID")
        REFERENCES "Sastanak" ("ID")
        ON DELETE CASCADE,

    CONSTRAINT fk_korisnik
        FOREIGN KEY ("KorisnikID")
        REFERENCES "Korisnik" ("ID")
        ON DELETE CASCADE
);
