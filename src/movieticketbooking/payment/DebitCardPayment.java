package movieticketbooking.payment;

/** Demonstration implementation of the Debit Card payment option. */
public final class DebitCardPayment extends AbstractPaymentMethod {
    @Override
    public String getName() {
        return "Debit Card";
    }

    @Override
    public boolean processPayment(int amount) {
        return confirmDemoPayment(amount);
    }
}
