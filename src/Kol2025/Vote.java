package Kol2025;

import java.sql.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Vote {
    Map<Candidate, Integer> votesForCandidate = new HashMap<>();
    private List<String> location = new ArrayList<>();

    public Vote(Map<Candidate, Integer> votesForCandidate, List<String> location) {
        this.votesForCandidate = votesForCandidate;
        this.location = location;
    }

    public static Vote fromCsvLine(String line, List<Candidate> candidates)
    {
        String[] parts = line.split(",");

        List<String> loc = new ArrayList<>();
        loc.add(parts[0]);
        loc.add(parts[1]);
        loc.add(parts[2]);

        Map<Candidate, Integer> votesMap = new HashMap<>();
        for (int i=0;i<candidates.size(); i++)
        {
            Candidate cand = candidates.get(i);
            int votes = Integer.parseInt(parts[i+3].trim());
            votesMap.put(cand,votes);
        }

        return new Vote(votesMap, loc);
    }

    public static Vote summarize(List<Vote> voteList)
    {
        Map<Candidate, Integer> totalVotes = new HashMap<>();
        for (Vote singleVote : voteList)
        {
            
        }
    }

}
