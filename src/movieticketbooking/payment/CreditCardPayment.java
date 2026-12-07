package movieticketbooking.payment;

/** Demonstration implementation of the Credit Card payment option. */
public final class CreditCardPayment extends AbstractPaymentMethod {
    @Override
    public String getName() {
        return "Credit Card";
    }

    @Override
    public boolean processPayment(int amount) {
        return confirmDemoPayment(amount);
    }
}
