package payment;

import exceptions.InvalidCardException;
import exceptions.PaymentException;

import java.util.Scanner;

public class CardAcceptor implements MoneyAcceptor {
    private static final int CARD_NUMBER_LENGTH = 16;
    private static final String ONE_TIME_PASSWORD = "1234";
    private static final int MAX_ATTEMPTS = 3;

    private final Scanner scanner;
    private int cardBalance;
    private int amount;

    public CardAcceptor(Scanner scanner, int cardBalance) {
        this.scanner = scanner;
        this.cardBalance = cardBalance;
    }

    @Override
    public String getTopUpTitle() {
        return "Приложить карту";
    }

    @Override
    public String topUp() throws PaymentException {
        String number = readText("Номер карты (16 цифр): ");
        if (number.length() != CARD_NUMBER_LENGTH || !number.matches("[0-9]+")) {
            throw new InvalidCardException("Неверный номер карты");
        }
        checkPassword();
        if (cardBalance == 0) {
            throw new PaymentException("На карте нет средств");
        }
        int sum = readSum();
        cardBalance = cardBalance - sum;
        amount = amount + sum;
        return "С карты списано: " + sum;
    }

    private void checkPassword() throws InvalidCardException {
        int attempt = 1;
        while (attempt <= MAX_ATTEMPTS) {
            String password = readText("Одноразовый пароль: ");
            if (password.equals(ONE_TIME_PASSWORD)) {
                return;
            }
            System.out.println("Неверный пароль");
            attempt = attempt + 1;
        }
        throw new InvalidCardException("Карта заблокирована: превышено число попыток");
    }

    private int readSum() {
        while (true) {
            String line = readText("Сумма списания с карты (1-" + cardBalance + "): ");
            try {
                int sum = Integer.parseInt(line);
                if (sum >= 1 && sum <= cardBalance) {
                    return sum;
                }
                System.out.println("Ошибка: сумма вне допустимого диапазона");
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число");
            }
        }
    }

    private String readText(String message) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Ошибка: ввод не должен быть пустым");
        }
    }

    @Override
    public int getAmount() {
        return amount;
    }

    @Override
    public void spend(int price) throws PaymentException {
        if (price > amount) {
            throw new PaymentException("Недостаточно средств на балансе");
        }
        amount = amount - price;
    }

    @Override
    public String giveBackAll() {
        int change = amount;
        cardBalance = cardBalance + change;
        amount = 0;
        return "Возвращено на карту: " + change;
    }
}
