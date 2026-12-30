package ir.ac.store.repository;

import ir.ac.store.model.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PaymentRepositoryTest {
    private final PaymentRepository payments = new InMemoryPaymentRepository();

    @Test
    void failedAttemptDoesNotConsumeAReference() {
        Payment failure = new Payment(1, 8, Money.of("90"), PaymentStatus.FAILED, "R1", Instant.EPOCH);
        payments.append(failure);
        assertFalse(payments.hasVerified("R1"));
        Payment retry = new Payment(payments.nextId(), 8, Money.of("90"),
                PaymentStatus.VERIFIED, "R1", Instant.EPOCH);
        payments.append(retry);
        assertTrue(payments.hasVerified("R1"));
        assertEquals(List.of(failure, retry), payments.history(8));
        assertTrue(payments.history(9).isEmpty());
    }

    @Test
    void duplicateWriteRaisesAnErrorAndPreservesHistory() {
        Payment first = new Payment(1, 2, Money.of("70"), PaymentStatus.VERIFIED, "R2", Instant.EPOCH);
        payments.append(first);
        assertThrows(DataAccessException.class, () -> payments.append(first));
        assertEquals(List.of(first), payments.history(2));
        assertEquals(2, payments.nextId());
    }
}
