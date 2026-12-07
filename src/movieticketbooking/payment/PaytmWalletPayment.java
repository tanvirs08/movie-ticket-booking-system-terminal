package movieticketbooking.payment;

/** Demonstration implementation of the Paytm Wallet payment option. */
public final class PaytmWalletPayment extends AbstractPaymentMethod {
    @Override
    public String getName() {
        return "Paytm Wallet";
    }

    @Override
    public boolean processPayment(int amount) {
        return confirmDemoPayment(amount);
    }
}
