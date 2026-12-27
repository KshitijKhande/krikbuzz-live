
package backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String teamA;
    private String teamB;

    private String status = "LIVE";

    private int totalOvers = 20;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Match() {}

    public Long getId() { return id; }
    public String getTeamA() { return teamA; }
    public String getTeamB() { return teamB; }
    public String getStatus() { return status; }
    public int getTotalOvers() { return totalOvers; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setTeamA(String teamA) { this.teamA = teamA; }
    public void setTeamB(String teamB) { this.teamB = teamB; }
    public void setStatus(String status) { this.status = status; }
    public void setTotalOvers(int totalOvers) {
        this.totalOvers = totalOvers;
    }
}
