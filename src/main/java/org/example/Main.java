package org.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");

//        UndoableSBTest sbBuilder = new UndoableSBTest();
//        HistoryManager history = new HistoryManager(sbBuilder, 10);

        /*
        history.backup();
        sbBuilder.append("Hello");
        System.out.println("text1: " + sbBuilder);

        history.backup();
        sbBuilder.append(" World");
        System.out.println("text2: " + sbBuilder);

        history.backup();
        sbBuilder.append(" Java");
        System.out.println("text3: " + sbBuilder);

        System.out.println("""
                
                === Undo ===""");
        history.undo();
        System.out.println("undo1: " + sbBuilder);

        history.undo();
        System.out.println("undo2: " + sbBuilder);

        history.undo();
        System.out.println("undo3: " + sbBuilder);

        System.out.println("undo4: " + history.undo()); // false
         */

        /*
        System.out.println("""
        === StringBuilder w/ undo() ===
        Введите 'help' для списка команд""");
        printHelp();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) break;
                String line = scanner.nextLine().trim();

                if (line.isEmpty()) continue;

                String command;
                String argument = "";
                int spaceIndex = line.indexOf(' ');

                if (spaceIndex == -1) {
                    command = line.toLowerCase();
                } else {
                    command = line.substring(0, spaceIndex).toLowerCase();
                    argument = line.substring(spaceIndex + 1);
                }

                switch (command) {
                    case "add":
                        if (argument.isEmpty()) {
                            System.out.println("add <текст>");
                        } else {
                            history.backup();
                            sbBuilder.append(argument);
                            System.out.println("""
                                    Добавлен текст:
                                    """ + sbBuilder);
                        }
                        break;

                    case "undo":
                        if (history.undo()) {
                            System.out.println("""
                                    Отменено
                                    """ + sbBuilder);
                        } else {
                            System.out.println("История пуста");
                        }
                        break;

                    case "print":
                        System.out.println("""
                                        Текущий текст:" +
                                        """ + sbBuilder);
                        break;

                    case "history":
                        System.out.println("""
                                Снимков в истории:
                                """ + history.getSize()
                                + """
                        максимум: """ + history.getMaxHistorySize());
                        break;

                    case "help":
                        printHelp();
                        break;

                    case "exit":
                    case "quit":
                        System.out.println("...");
                        return;

                    default:
                        System.out.println("?Неизвестная команда? " + command + " Введите 'help'");
                }
            }
        }

        System.out.println("""
                Ввод завершен""");
    }

    private static void printHelp() {
        System.out.println("""
                  команды:
                  add <текст> - добавить текст в конец (сохраняет снимок)
                  undo        - отменить последнее
                  print       - показать текущий текст
                  size        - показать размер истории
                  help        - это меню
                  exit        - выход""");
         */
    }
}