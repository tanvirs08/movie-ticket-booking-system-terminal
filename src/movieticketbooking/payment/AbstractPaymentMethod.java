package movieticketbooking.payment;

/** Shared behaviour for demonstration-only payment methods. */
public abstract class AbstractPaymentMethod implements PaymentMethod {
    protected boolean confirmDemoPayment(int amount) {
        System.out.println("\n[DEMO PAYMENT] " + getName() + " selected.");
        System.out.println("Amount: " + amount + " (project currency units)");
        System.out.println("This is a classroom simulation. No real money is charged.");
        return true;
    }
}
