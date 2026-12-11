package payment;

import exceptions.PaymentException;

public interface MoneyAcceptor {
    String getTopUpTitle();

    String topUp() throws PaymentException;

    int getAmount();

    void spend(int price) throws PaymentException;

    String giveBackAll();
}
