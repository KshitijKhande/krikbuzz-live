
package backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "balls",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"match_id", "seq"}
    )
)
public class Ball {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    private Long seq;
    private int innings;
    private int overNumber;
    private int ballInOver;

    private String batter;
    private String bowler;

    private int runs;
    private int extraRuns;

    private String extraType = "NONE";

    private boolean wicket;
    private boolean legalDelivery = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Ball() {}

    public Long getId() { return id; }
    public Match getMatch() { return match; }
    public Long getSeq() { return seq; }
    public int getInnings() { return innings; }
    public int getOverNumber() { return overNumber; }
    public int getBallInOver() { return ballInOver; }
    public String getBatter() { return batter; }
    public String getBowler() { return bowler; }
    public int getRuns() { return runs; }
    public int getExtraRuns() { return extraRuns; }
    public String getExtraType() { return extraType; }
    public boolean isWicket() { return wicket; }
    public boolean isLegalDelivery() { return legalDelivery; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setMatch(Match match) { this.match = match; }
    public void setSeq(Long seq) { this.seq = seq; }
    public void setInnings(int innings) { this.innings = innings; }
    public void setOverNumber(int overNumber) { this.overNumber = overNumber; }
    public void setBallInOver(int ballInOver) { this.ballInOver = ballInOver; }
    public void setBatter(String batter) { this.batter = batter; }
    public void setBowler(String bowler) { this.bowler = bowler; }
    public void setRuns(int runs) { this.runs = runs; }
    public void setExtraRuns(int extraRuns) { this.extraRuns = extraRuns; }
    public void setExtraType(String extraType) { this.extraType = extraType; }
    public void setWicket(boolean wicket) { this.wicket = wicket; }
    public void setLegalDelivery(boolean legalDelivery) {
        this.legalDelivery = legalDelivery;
    }
}
