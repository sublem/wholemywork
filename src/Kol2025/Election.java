package Kol2025;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Election {
    private List<Candidate> candidates = new ArrayList<>();

    private ElectionTurn firstTurn;
    private ElectionTurn secondTurn;

    public ElectionTurn getFirstTurn() {
        return firstTurn;
    }

    public ElectionTurn getSecondTurn() {
        return secondTurn;
    }

    public void populate()
    {
        populateCandidates("kandydaci.txt");
        this.firstTurn = new ElectionTurn(getCandidatesCopy());
        this.firstTurn.populate("1.csv");
    }

    public void populateCandidates(String path)
    {
        try {
            List<String> lines = Files.readAllLines(Paths.get(path));
            for (String line : lines) {
                if (!line.isBlank()) {
                    this.candidates.add(new Candidate(line.trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла кандидатов: " + e.getMessage());
        }
        }

        public List<Candidate> getCandidatesCopy() {
        return new ArrayList<>(candidates);
        
    }



}




