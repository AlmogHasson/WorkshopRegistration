package patmal.workshops.student.impl.logic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.commons.validator.routines.EmailValidator;

final class OperationValidation {
    private static final Logger LOGGER = LogManager.getLogger(OperationValidation.class);

    private OperationValidation() {
    }

    static void validateEmail(String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            throw rejected("Invalid email address.");
        }
    }

    static IllegalArgumentException rejected(String message) {
        return rejected(message, null);
    }

    static IllegalArgumentException rejected(String message, Throwable cause) {
        LOGGER.warn("Operation rejected: {}", message);
        return new IllegalArgumentException(message, cause);
    }
}
