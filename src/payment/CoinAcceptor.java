package payment;

import exceptions.PaymentException;

public class CoinAcceptor implements MoneyAcceptor {
    private static final int COIN_STEP = 10;

    private int amount;

    public CoinAcceptor(int amount) {
        this.amount = amount;
    }

    @Override
    public String getTopUpTitle() {
        return "Пополнить баланс";
    }

    @Override
    public String topUp() {
        amount = amount + COIN_STEP;
        return "Вы пополнили баланс на " + COIN_STEP;
    }

    @Override
    public int getAmount() {
        return amount;
    }

    @Override
    public void spend(int price) throws PaymentException {
        if (price > amount) {
            throw new PaymentException("Недостаточно монет на балансе");
        }
        amount = amount - price;
    }

    @Override
    public String giveBackAll() {
        int change = amount;
        amount = 0;
        return "Возвращено монет: " + change;
    }
}
