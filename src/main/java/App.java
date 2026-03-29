//package main.java;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class App {

    private static final Logger logger = LogManager.getLogger(App.class);
    private static final Dictionary dictionary = new Dictionary();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println(" Словарь терминов");
        System.out.println("Доступные команды:");
        System.out.println("  /add    - добавить термин");
        System.out.println("  /search - найти термин");
        System.out.println("  /delete - удалить термин");
        System.out.println("  /list   - показать все термины");
        System.out.println("  /exit   - выход");
        System.out.println("=".repeat(40));

        while (running) {
            System.out.print("\n> ");
            String command = scanner.nextLine().trim().toLowerCase();

            logger.info("Пользователь ввёл команду: {}", command);

            switch (command) {
                case "/add":
                    addTerm(scanner);
                    break;
                case "/search":
                    searchTerm(scanner);
                    break;
                case "/delete":
                    deleteTerm(scanner);
                    break;
                case "/list":
                    listAllTerms();
                    break;
                case "/exit":
                    running = false;
                    dictionary.saveToFile();
                    logger.info("Выход из программы");
                    System.out.println("👋 До свидания!");
                    break;
                default:
                    logger.warn("Неизвестная команда: {}", command);
                    System.out.println(" Неизвестная команда. Введите /add, /search, /delete, /list или /exit");
            }
        }

        scanner.close();
    }

    private static void addTerm(Scanner scanner) {
        System.out.print("Введите термин: ");
        String term = scanner.nextLine().trim();

        if (term.isEmpty()) {
            logger.warn("Попытка добавить пустой термин");
            System.out.println(" Термин не может быть пустым");
            return;
        }

        if (dictionary.containsTerm(term)) {
            logger.info("Попытка добавить существующий термин: {}", term);
            System.out.print(" Термин уже существует. Перезаписать определение? (да/нет): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (!answer.equals("да") && !answer.equals("yes")) {
                System.out.println(" Добавление отменено");
                return;
            }
        }

        System.out.print("Введите определение: ");
        String definition = scanner.nextLine().trim();

        if (definition.isEmpty()) {
            logger.warn("Попытка добавить термин с пустым определением: {}", term);
            System.out.println(" Определение не может быть пустым");
            return;
        }

        dictionary.addTerm(term, definition);
        logger.info("Добавлен термин: {} = {}", term, definition);
        System.out.println(" Термин успешно добавлен!");
    }

    private static void searchTerm(Scanner scanner) {
        System.out.print("Введите термин для поиска: ");
        String term = scanner.nextLine().trim();

        if (term.isEmpty()) {
            logger.warn("Поиск по пустому термину");
            System.out.println(" Термин не может быть пустым");
            return;
        }

        String definition = dictionary.getDefinition(term);
        if (definition != null) {
            logger.info("Найден термин: {}", term);
            System.out.println(" " + term + " = " + definition);
        } else {
            logger.info("Термин не найден: {}", term);
            System.out.println("Термин \"" + term + "\" не найден");
        }
    }

    private static void deleteTerm(Scanner scanner) {
        System.out.print("Введите термин для удаления: ");
        String term = scanner.nextLine().trim();

        if (term.isEmpty()) {
            logger.warn("Попытка удалить пустой термин");
            System.out.println("Термин не может быть пустым");
            return;
        }

        if (dictionary.containsTerm(term)) {
            System.out.print("Вы уверены, что хотите удалить термин \"" + term + "\"? (да/нет): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("да") || answer.equals("yes")) {
                dictionary.deleteTerm(term);
                logger.info("Удалён термин: {}", term);
                System.out.println("Термин удалён");
            } else {
                System.out.println("Удаление отменено");
            }
        } else {
            logger.info("Попытка удалить несуществующий термин: {}", term);
            System.out.println("Термин \"" + term + "\" не найден");
        }
    }

    private static void listAllTerms() {
        var allTerms = dictionary.getAllTerms();
        if (allTerms.isEmpty()) {
            logger.info("Запрос списка терминов — словарь пуст");
            System.out.println("Словарь пуст");
        } else {
            logger.info("Запрос списка терминов — найдено {} записей", allTerms.size());
            System.out.println("Все термины (" + allTerms.size() + "):");
            for (var entry : allTerms.entrySet()) {
                System.out.println("  • " + entry.getKey() + " = " + entry.getValue());
            }
        }
    }
}