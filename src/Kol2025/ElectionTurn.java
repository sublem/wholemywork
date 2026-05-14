package Kol2025;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ElectionTurn {
    private List<Candidate> candidates;
    private List<Vote> votes = new ArrayList<>();

    public ElectionTurn(List<Candidate> candidatesCopy) {
        this.candidates = candidatesCopy;
    }

    public void populate(String path)
    {
        try {
            List<String> lines = Files.readAllLines(Paths.get(path));
            for (String line : lines) {
                if (!line.isBlank()) {
                    Vote newVote = Vote.fromCsvLine(line.trim(), this.candidates);
                    this.votes.add(newVote);
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла кандидатов: " + e.getMessage());
        }
    }
    

    public void setCandidates(List<Candidate> candidates) {
        this.candidates = candidates;
    }
}
