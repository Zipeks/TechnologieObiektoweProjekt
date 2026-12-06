package pl.edu.agh.to.hospital.patient;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class Pesel {
    private static final int[] WEIGHTS = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};

    @Column(name = "pesel", nullable = false, unique = true, length = 11)
    private String value;

    protected Pesel() {
    }

    public Pesel(String value) {
        validate(value);
        this.value = value;
    }

    private static void validate(String value) {
        if (value == null || !value.matches("\\d{11}")) {
            throw new IllegalArgumentException("PESEL must consist of exactly 11 digits");
        }
        if (!hasValidBirthDate(value)) {
            throw new IllegalArgumentException("PESEL contains an invalid birth date");
        }
        if (!hasValidChecksum(value)) {
            throw new IllegalArgumentException("PESEL has an invalid checksum");
        }
    }

    private static boolean hasValidBirthDate(String pesel) {
        int yearPart = Integer.parseInt(pesel.substring(0, 2));
        int monthPart = Integer.parseInt(pesel.substring(2, 4));
        int day = Integer.parseInt(pesel.substring(4, 6));

        int century;
        int month;
        if (monthPart >= 1 && monthPart <= 12) {
            century = 1900; month = monthPart;
        } else if (monthPart >= 21 && monthPart <= 32) {
            century = 2000; month = monthPart - 20;
        } else if (monthPart >= 41 && monthPart <= 52) {
            century = 2100; month = monthPart - 40;
        } else if (monthPart >= 61 && monthPart <= 72) {
            century = 2200; month = monthPart - 60;
        } else if (monthPart >= 81 && monthPart <= 92) {
            century = 1800; month = monthPart - 80;
        } else {
            return false;
        }

        try {
            LocalDate.of(century + yearPart, month, day);
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }

    private static boolean hasValidChecksum(String pesel) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            sum += (pesel.charAt(i) - '0') * WEIGHTS[i];
        }
        int expectedCheckDigit = (10 - (sum % 10)) % 10;
        int actualCheckDigit = pesel.charAt(10) - '0';
        return expectedCheckDigit == actualCheckDigit;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pesel other)) return false;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
