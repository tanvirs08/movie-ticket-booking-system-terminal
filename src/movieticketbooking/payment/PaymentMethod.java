package movieticketbooking.payment;

/** Abstraction for the payment options available in the application. */
public interface PaymentMethod {
    String getName();
    boolean processPayment(int amount);
}
