package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "gcounter_entries",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_gcounter_post_replica", columnNames = {"post_id", "replica_id"})
        }
)
public class GCounterEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="post_id", nullable=false)
    private Long postId;

    @Column(name="replica_id", nullable=false, length=64)
    private String replicaId;

    @Column(name="cnt", nullable=false)
    private Long count;

    public GCounterEntry() {}

    public GCounterEntry(Long postId, String replicaId, Long count) {
        this.postId = postId;
        this.replicaId = replicaId;
        this.count = count;
    }

    public Long getId() { return id; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public String getReplicaId() { return replicaId; }
    public void setReplicaId(String replicaId) { this.replicaId = replicaId; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }
}
