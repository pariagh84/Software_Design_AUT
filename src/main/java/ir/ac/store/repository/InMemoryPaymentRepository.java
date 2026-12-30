package ir.ac.store.repository;

import ir.ac.store.model.*;
import java.util.*;

public final class InMemoryPaymentRepository implements PaymentRepository {
    private final AvailableId availableId = new AvailableId();
    private final Map<Integer, Payment> rows = new LinkedHashMap<>();

    @Override
    public int nextId() {
        return availableId.findIn(rows.keySet());
    }

    @Override
    public boolean hasVerified(String reference) {
        return rows.values().stream().anyMatch(p -> p.status() == PaymentStatus.VERIFIED
                && p.reference().equals(reference));
    }

    @Override
    public void append(Payment payment) {
        if (rows.putIfAbsent(payment.id(), payment) != null) {
            throw new DataAccessException("Duplicate payment attempt");
        }
    }

    @Override
    public List<Payment> history(int orderId) {
        return rows.values().stream().filter(p -> p.orderId() == orderId).toList();
    }
}
