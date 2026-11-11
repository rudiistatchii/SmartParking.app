package model;

public enum JenisKendaraan {
    MOTOR("Motor"),
    MOBIL("Mobil");

    private final String label;

    JenisKendaraan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
