package com.example.lab6.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "polls")
@NamedQuery(
        name = "Poll.findActiveByOwnerNamed",
        query = "SELECT DISTINCT p FROM Poll p LEFT JOIN FETCH p.candidates " +
                "WHERE p.active = true AND LOWER(p.ownerName) = LOWER(:ownerName) ORDER BY p.id"
)
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "owner_name", nullable = false, length = 100)
    private String ownerName;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<Candidate> candidates = new ArrayList<>();

    public Poll() {}

    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);
        candidate.setPoll(this);
    }

    public void clearCandidates() {
        for (Candidate c : candidates) {
            c.setPoll(null);
        }
        candidates.clear();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<Candidate> getCandidates() { return candidates; }
    public void setCandidates(List<Candidate> candidates) { this.candidates = candidates; }
}