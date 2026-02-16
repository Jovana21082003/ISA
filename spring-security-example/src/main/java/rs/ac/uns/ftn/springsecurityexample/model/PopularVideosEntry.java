package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

@Entity
@Table(name = "popular_videos_entry",
        uniqueConstraints = @UniqueConstraint(name = "uq_run_rank", columnNames = {"run_id", "rank"}))
public class PopularVideosEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "run_id", nullable = false)
    private PopularVideosRun run;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(nullable = false)
    private int rank; // 1..3

    @Column(nullable = false)
    private double score;

    public PopularVideosEntry() {}

    public PopularVideosEntry(PopularVideosRun run, Post post, int rank, double score) {
        this.run = run;
        this.post = post;
        this.rank = rank;
        this.score = score;
    }

    public Long getId() { return id; }
    public PopularVideosRun getRun() { return run; }
    public Post getPost() { return post; }
    public int getRank() { return rank; }
    public double getScore() { return score; }
}