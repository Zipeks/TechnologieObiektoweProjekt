package pl.edu.agh.to.hospital.doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Pwz {

    private static final int[] WEIGHTS = {1, 2, 3, 4, 5, 6};

    @Column(name = "pwz", nullable = false, unique = true, length = 7)
    private String value;

    protected Pwz() {

    }

    public Pwz(String value) {
        validate(value);
        this.value = value;
    }

    private static void validate(String value) {
        if (value == null || !value.matches("[1-9]\\d{6}")) {
            throw new IllegalArgumentException("PWZ must consist of 7 digits and cannot start with 0");
        }

        if (!hasValidChecksum(value)) {
            throw new IllegalArgumentException("PWZ has an invalid checksum");
        }
    }

    // Poprawny format KABCDEF
    // K - suma kontrolna
    // ABCDEF - wartości mnożone razy wagi od 1 do 6
    // Spodziewany wynik to (ABCDEF * wagi) % 11 = K

    private static boolean hasValidChecksum(String pwz) {
        int sum = 0;
        for (int i = 1; i < 7; i++) {
            sum += (pwz.charAt(i) - '0') * WEIGHTS[i-1];
        }
        int expectedCheckDigit = sum % 11;
        int actualCheckDigit = pwz.charAt(0) - '0';
        return expectedCheckDigit == actualCheckDigit;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Pwz pwz = (Pwz) o;
        return Objects.equals(value, pwz.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
