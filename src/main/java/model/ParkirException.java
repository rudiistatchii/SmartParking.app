package model;

/**
 * Custom Exception untuk validasi dan aturan bisnis parkir (Pertemuan 10).
 */
public class ParkirException extends Exception {
    public ParkirException(String pesan) {
        super(pesan);
    }
}
