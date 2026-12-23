package edu.sst.campusequipmentlending.exception;

public class DuplicateLendingDeskProfileEmailException extends RuntimeException {
    public DuplicateLendingDeskProfileEmailException() {
        super("Contact email already belongs to another lending desk");
    }
}
