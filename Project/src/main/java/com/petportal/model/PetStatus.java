package com.petportal.model;

import com.petportal.common.exception.InvalidRequestException;

/**
 * Sealed status hierarchy (Java 17+ sealed types + Java 21 records and exhaustive pattern switches).
 * The compiler knows every permitted subtype, so a switch over PetStatus needs no default branch.
 */
public sealed interface PetStatus permits PetStatus.Available, PetStatus.Reserved, PetStatus.Adopted {

    PetStatus AVAILABLE = new Available();
    PetStatus RESERVED = new Reserved();
    PetStatus ADOPTED = new Adopted();

    /** The value stored in the database column. */
    String code();

    record Available() implements PetStatus {
        @Override
        public String code() {
            return "AVAILABLE";
        }
    }

    record Reserved() implements PetStatus {
        @Override
        public String code() {
            return "RESERVED";
        }
    }

    record Adopted() implements PetStatus {
        @Override
        public String code() {
            return "ADOPTED";
        }
    }

    static PetStatus fromCode(String code) {
        return switch (code) {
            case "AVAILABLE" -> AVAILABLE;
            case "RESERVED" -> RESERVED;
            case "ADOPTED" -> ADOPTED;
            default -> throw new InvalidRequestException("Unknown pet status: " + code);
        };
    }
}
