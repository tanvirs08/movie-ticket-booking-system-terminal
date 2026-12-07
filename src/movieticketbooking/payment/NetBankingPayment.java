package movieticketbooking.payment;

/** Demonstration implementation of the Net Banking payment option. */
public final class NetBankingPayment extends AbstractPaymentMethod {
    @Override
    public String getName() {
        return "Net Banking";
    }

    @Override
    public boolean processPayment(int amount) {
        return confirmDemoPayment(amount);
    }
}
