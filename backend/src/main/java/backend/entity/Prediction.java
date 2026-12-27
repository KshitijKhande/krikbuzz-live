
package backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "predictions",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"match_id", "user_id", "innings", "over_number"}
        )
    }
)
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "match_id")
    private Match match;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private int innings;

    @Column(name = "over_number")
    private int overNumber;

    private String bucket;

    private Integer actualRuns;

    private Integer points = 0;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Prediction() {}

    public Long getId() { return id; }
    public Match getMatch() { return match; }
    public User getUser() { return user; }
    public int getInnings() { return innings; }
    public int getOverNumber() { return overNumber; }
    public String getBucket() { return bucket; }
    public Integer getActualRuns() { return actualRuns; }
    public Integer getPoints() { return points; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setMatch(Match match) { this.match = match; }
    public void setUser(User user) { this.user = user; }
    public void setInnings(int innings) { this.innings = innings; }
    public void setOverNumber(int overNumber) { this.overNumber = overNumber; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public void setActualRuns(Integer actualRuns) { this.actualRuns = actualRuns; }
    public void setPoints(Integer points) { this.points = points; }
}
