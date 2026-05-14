import minikd1.Main;1. Candidate
package election;

// Рекорд - это краткая форма класса.
// Java сама создаст поле name, конструктор и метод name().
public record Candidate(String name) {
}


2. NoWinnerException.java (Шаг 12)
    package election;

// Наша собственная ошибка на случай, если никто не набрал > 50%
public class NoWinnerException extends Exception {
    public NoWinnerException(String message) {
        super(message);
    }
}

3. Vote.java
package election;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Vote {
    private final Map<Candidate, Integer> votesForCandidate;
    private final List<String> location;

    // Шаг 11: Кэширование. Сохраняем общую сумму, чтобы не считать её каждый раз.
    private Integer totalVotesCache = null;

    public Vote(List<String> location, Map<Candidate, Integer> votesForCandidate) {
        this.location = new ArrayList<>(location);
        this.votesForCandidate = new HashMap<>(votesForCandidate);
    }

    // Шаг 6: Парсинг строки CSV
    public static Vote fromCsvLine(String line, List<Candidate> candidates) {
        String[] parts = line.split(",");

        List<String> loc = new ArrayList<>();
        loc.add(parts[0].trim());
        loc.add(parts[1].trim());
        loc.add(parts[2].trim());

        Map<Candidate, Integer> votesMap = new HashMap<>();
        for (int i = 0; i < candidates.size(); i++) {
            // Данные о голосах начинаются с 3-го индекса
            int v = Integer.parseInt(parts[i + 3].trim());
            votesMap.put(candidates.get(i), v);
        }
        return new Vote(loc, votesMap);
    }

    // Шаг 8: Суммирование списка объектов Vote в один
    public static Vote summarize(List<Vote> votesList) {
        Map<Candidate, Integer> totalMap = new HashMap<>();

        for (Vote v : votesList) {
            for (Map.Entry<Candidate, Integer> entry : v.votesForCandidate.entrySet()) {
                Candidate cand = entry.getKey();
                int currentVotes = entry.getValue();

                int oldTotal = totalMap.getOrDefault(cand, 0);
                totalMap.put(cand, oldTotal + currentVotes);
            }
        }

        // Возвращаем пустую локацию и сумму
        return new Vote(new ArrayList<>(), totalMap);
    }

    // Шаг 9: Получение голосов
    public int getVotesFor(Candidate c) {
        return votesForCandidate.getOrDefault(c, 0);
    }

    // Шаг 11: Метод с кэшированием суммы (чтобы цикл бегал только один раз)
    public int getTotalVotes() {
        if (totalVotesCache == null) {
            int sum = 0;
            for (int v : votesForCandidate.values()) {
                sum += v;
            }
            totalVotesCache = sum; // Запоминаем навсегда
        }
        return totalVotesCache;
    }

    // Шаг 9: Расчет процента
    public double getPercentageFor(Candidate c) {
        int total = getTotalVotes();
        if (total == 0) return 0.0;

        return ((double) getVotesFor(c) / total) * 100;
    }

    public List<String> getLocation() {
        return location;
    }

    public Map<Candidate, Integer> getVotesMap() {
        return votesForCandidate;
    }

    // Шаг 10: Форматированный вывод результатов
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (Candidate cand : votesForCandidate.keySet()) {
            double percent = getPercentageFor(cand);
            // %.2f означает 2 знака после запятой
            sb.append(String.format("%s: %.2f%%\n", cand.name(), percent));
        }

        return sb.toString();
    }
}

4. ElectionTurn.java
package election;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ElectionTurn {
    private final List<Candidate> candidates;
    private final List<Vote> votes = new ArrayList<>();

    // Конструктор получает список кандидатов, которые участвуют в этом туре
    public ElectionTurn(List<Candidate> candidates) {
        this.candidates = candidates;
    }

    // Шаг 7: Загрузка голосов из CSV файла
    public void populate(String path) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(path));
            for (String line : lines) {
                if (!line.isBlank()) {
                    // Используем метод fromCsvLine, который мы написали в классе Vote
                    votes.add(Vote.fromCsvLine(line, candidates));
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + path);
        }
    }

    // Шаг 12: Поиск победителя в туре
    public Candidate getWinner() throws NoWinnerException {
        // Суммируем все голоса в один большой объект
        Vote totalResult = Vote.summarize(votes);

        // Ищем, набрал ли кто-то больше 50%
        for (Candidate c : candidates) {
            if (totalResult.getPercentageFor(c) > 50.0) {
                return c;
            }
        }

        // Если победителя нет, выбрасываем нашу ошибку
        throw new NoWinnerException("Победитель не определен в этом туре.");
    }

    // Шаг 14: Поиск двух лучших для второго тура (если первый тур не выявил победителя)
    public List<Candidate> getTopTwo() {
        Vote totalResult = Vote.summarize(votes);

        // Копируем список кандидатов, чтобы его отсортировать
        List<Candidate> sortedCandidates = new ArrayList<>(candidates);

        // Сортируем по убыванию голосов (от большего к меньшему)
        sortedCandidates.sort((c1, c2) -> {
            int votesC1 = totalResult.getVotesFor(c1);
            int votesC2 = totalResult.getVotesFor(c2);
            return Integer.compare(votesC2, votesC1); // c2 сравниваем с c1 для убывания
        });

        // Берем первых двух (или меньше, если кандидатов изначально было мало)
        List<Candidate> topTwo = new ArrayList<>();
        if (sortedCandidates.size() > 0) topTwo.add(sortedCandidates.get(0));
        if (sortedCandidates.size() > 1) topTwo.add(sortedCandidates.get(1));

        return topTwo;
    }

    public List<Vote> getVotes() {
        return votes;
    }
}

5.Election.java
package election;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Election {
    private final List<Candidate> candidates = new ArrayList<>();
    private ElectionTurn firstTurn;
    private ElectionTurn secondTurn;

    // Шаг 2: Получение копии кандидатов
    public List<Candidate> getCandidatesCopy() {
        return new ArrayList<>(this.candidates);
    }

    // Шаг 3: Загрузка кандидатов из файла
    public void populateCandidates(String path) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(path));
            for (String line : lines) {
                if (!line.isBlank()) {
                    candidates.add(new Candidate(line.trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки кандидатов: " + e.getMessage());
        }
    }

    // Шаги 3, 4, 7, 13: Главный метод запуска
    public void populate() {
        populateCandidates("kandydaci.txt");

        // Инициализируем и загружаем первый тур
        firstTurn = new ElectionTurn(getCandidatesCopy());
        firstTurn.populate("1.csv");

        // Логика проверки второго тура (Шаг 13)
        try {
            Candidate winner = firstTurn.getWinner();
            System.out.println("Победитель определен в первом туре: " + winner.name());
        } catch (NoWinnerException e) {
            System.out.println(e.getMessage() + " Начинаем второй тур...");
            // Берем Топ-2 из первого тура и создаем второй
            secondTurn = new ElectionTurn(firstTurn.getTopTwo());
            secondTurn.populate("2.csv");
        }
    }

    // Шаг 16: Точное сравнение локаций (фильтра)
    private boolean doesLocationMatch(List<String> filter, List<String> actualLoc) {
        if (filter.size() > actualLoc.size()) return false;

        for (int i = 0; i < filter.size(); i++) {
            if (!filter.get(i).equals(actualLoc.get(i))) {
                return false;
            }
        }
        return true;
    }

    // Шаги 16-17: Фильтрация и суммирование голосов по локации (например, только для Люблина)
    public Vote summarize(List<String> filter) {
        List<Vote> filteredVotes = new ArrayList<>();

        for (Vote v : firstTurn.getVotes()) {
            if (doesLocationMatch(filter, v.getLocation())) {
                filteredVotes.add(v);
            }
        }

        // Используем метод из класса Vote для слияния отфильтрованных голосов
        return Vote.summarize(filteredVotes);
    }
}

6.VoivodeshipMap.java
package election;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VoivodeshipMap {
    // Мапа, где ключ - название региона, а значение - код для рисования SVG
    protected Map<String, String> voivodeshipPaths = new HashMap<>();

    // Шаг 15: Защищенный метод, который возвращает цвет региона
    protected String getColor(String voivodeshipName) {
        return "#cccccc"; // Серый цвет по умолчанию
    }

    // Шаг 19: Метод, который достает все ключи из мапы и превращает их в список
    public List<String> getVoivodeshipNames() {
        return new ArrayList<>(voivodeshipPaths.keySet());
    }
}

7.SelectableMap.java
package election;

// extends означает "наследует всё от VoivodeshipMap"
public class SelectableMap extends VoivodeshipMap {
    private String selectedVoivodeship = ""; // Какой регион сейчас выбран

    public void select(String name) {
        this.selectedVoivodeship = name;
    }

    // Переопределяем (заменяем) метод родителя
    @Override
    protected String getColor(String name) {
        // Если просят цвет выбранного региона - красим в красный
        if (name.equals(selectedVoivodeship)) {
            return "red";
        }
        // Для всех остальных регионов - спрашиваем цвет у родителя (он вернет серый)
        return super.getColor(name);
    }
}
8.VoteMap.java
package election;

import java.util.Collections;
import java.util.Map;

public class VoteMap extends VoivodeshipMap {
    private final Election election;

    // Конструктор принимает наш главный класс выборов, чтобы иметь доступ к голосам
    public VoteMap(Election election) {
        this.election = election;
    }

    @Override
    protected String getColor(String name) {
        // 1. Создаем фильтр только из одного воеводства
        // Collections.singletonList - это быстрый способ создать List из 1 элемента
        Vote regionResult = election.summarize(Collections.singletonList(name));

        // 2. Ищем, у кого больше всего голосов в этом регионе
        Candidate winner = null;
        int maxVotes = -1;

        for (Map.Entry<Candidate, Integer> entry : regionResult.getVotesMap().entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                winner = entry.getKey();
            }
        }

        // 3. Возвращаем цвет в зависимости от имени победителя
        if (winner == null) return "gray";

        // Используем .contains(), чтобы не писать имя целиком
        if (winner.name().contains("Duda")) return "blue";
        if (winner.name().contains("Trzaskowski")) return "orange";
        if (winner.name().contains("Hołownia")) return "yellow";

        return "green"; // Для остальных кандидатов
    }
}
9. Main
package election;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ЗАПУСК СИСТЕМЫ ВЫБОРОВ ===");

        // 1. Создаем главный объект выборов
        Election election = new Election();

        // 2. Запускаем метод populate()
        // Он загрузит kandydaci.txt, создаст первый тур, загрузит 1.csv
        // Попытается найти победителя. Если его нет — создаст второй тур и загрузит 2.csv.
        System.out.println("\n[ЭТАП 1] Чтение файлов и проведение туров...");
        election.populate();

        // 3. Тестируем фильтрацию и суммирование (Шаги 16-18)
        System.out.println("\n[ЭТАП 2] Тест фильтра: Результаты по Люблинскому воеводству (lubelskie)");
        // List.of("lubelskie") создает список-фильтр из одного элемента
        Vote lubelskieResults = election.summarize(List.of("lubelskie"));

        // Выводим результаты благодаря нашему красивому методу toString() в классе Vote
        System.out.println("Голоса в регионе:");
        System.out.println(lubelskieResults.toString());

        // 4. Тестируем карту и цвета (Шаг 21)
        System.out.println("[ЭТАП 3] Тест Карты: Цвет региона");
        VoteMap map = new VoteMap(election);
        // Спрашиваем у карты, в какой цвет красить Люблинское воеводство
        String color = map.getColor("lubelskie");
        System.out.println("Цвет для lubelskie на карте: " + color);

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}
}