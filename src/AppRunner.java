import enums.ActionLetter;
import exceptions.PaymentException;
import model.*;
import payment.CardAcceptor;
import payment.CoinAcceptor;
import payment.MoneyAcceptor;
import util.UniversalArray;
import util.UniversalArrayImpl;

import java.util.Scanner;

public class AppRunner {

    private static final Scanner scanner = new Scanner(System.in);

    private final UniversalArray<Product> products = new UniversalArrayImpl<>();

    private final MoneyAcceptor moneyAcceptor;

    private static boolean isExit = false;

    private AppRunner(MoneyAcceptor moneyAcceptor) {
        products.addAll(new Product[]{
                new Water(ActionLetter.B, 20),
                new CocaCola(ActionLetter.C, 50),
                new Soda(ActionLetter.D, 30),
                new Snickers(ActionLetter.E, 80),
                new Mars(ActionLetter.F, 80),
                new Pistachios(ActionLetter.G, 130)
        });
        this.moneyAcceptor = moneyAcceptor;
    }

    public static void run() {
        MoneyAcceptor acceptor = chooseAcceptor();
        AppRunner app = new AppRunner(acceptor);
        while (!isExit) {
            app.startSimulation();
        }
    }

    private static MoneyAcceptor chooseAcceptor() {
        while (true) {
            System.out.println("Выберите способ оплаты:");
            System.out.println(" 1 - Монеты");
            System.out.println(" 2 - Банковская карта");
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                return new CoinAcceptor(100);
            }
            if (choice.equals("2")) {
                return new CardAcceptor(scanner, 500);
            }
            System.out.println("Недопустимый выбор. Попробуйте еще раз.");
        }
    }

    private void startSimulation() {
        print("В автомате доступны:");
        showProducts(products);

        print("Монет на сумму: " + moneyAcceptor.getAmount());

        UniversalArray<Product> allowProducts = new UniversalArrayImpl<>();
        allowProducts.addAll(getAllowedProducts().toArray());
        chooseAction(allowProducts);

    }

    private UniversalArray<Product> getAllowedProducts() {
        UniversalArray<Product> allowProducts = new UniversalArrayImpl<>();
        for (int i = 0; i < products.size(); i++) {
            if (moneyAcceptor.getAmount() >= products.get(i).getPrice()) {
                allowProducts.add(products.get(i));
            }
        }
        return allowProducts;
    }

    private void chooseAction(UniversalArray<Product> products) {
        print(" a - " + moneyAcceptor.getTopUpTitle());
        showActions(products);
        print(" h - Выйти");
        String input = fromConsole().trim();
        if (input.isEmpty()) {
            print("Пустой ввод. Попробуйте еще раз.");
            chooseAction(products);
            return;
        }
        String action = input.substring(0, 1);
        if ("a".equalsIgnoreCase(action)) {
            topUp();
            return;
        }
        if ("h".equalsIgnoreCase(action)) {
            print(moneyAcceptor.giveBackAll());
            isExit = true;
            return;
        }
        try {
            boolean bought = false;
            for (int i = 0; i < products.size(); i++) {
                if (products.get(i).getActionLetter().equals(ActionLetter.valueOf(action.toUpperCase()))) {
                    moneyAcceptor.spend(products.get(i).getPrice());
                    print("Вы купили " + products.get(i).getName());
                    bought = true;
                    break;
                }
            }
            if (!bought) {
                print("Этот товар сейчас недоступен. Попробуйте еще раз.");
            }
        } catch (IllegalArgumentException e) {
            print("Недопустимая буква. Попрбуйте еще раз.");
            chooseAction(products);
        } catch (PaymentException e) {
            print("Ошибка оплаты: " + e.getMessage());
        }
    }

    private void topUp() {
        try {
            String message = moneyAcceptor.topUp();
            print(message);
        } catch (PaymentException e) {
            print("Ошибка оплаты: " + e.getMessage());
        }
    }

    private void showActions(UniversalArray<Product> products) {
        for (int i = 0; i < products.size(); i++) {
            print(String.format(" %s - %s", products.get(i).getActionLetter().getValue(), products.get(i).getName()));
        }
    }

    private String fromConsole() {
        return scanner.nextLine();
    }

    private void showProducts(UniversalArray<Product> products) {
        for (int i = 0; i < products.size(); i++) {
            print(products.get(i).toString());
        }
    }

    private void print(String msg) {
        System.out.println(msg);
    }
}
