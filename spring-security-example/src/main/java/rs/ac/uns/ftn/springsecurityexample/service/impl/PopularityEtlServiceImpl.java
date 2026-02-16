package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosEntry;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosRun;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.repository.PopularVideosEntryRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PopularVideosRunRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;
import rs.ac.uns.ftn.springsecurityexample.service.PopularityEtlService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PopularityEtlServiceImpl implements PopularityEtlService {

    private final JdbcTemplate jdbc;
    private final PopularVideosRunRepository runRepo;
    private final PopularVideosEntryRepository entryRepo;
    private final PostRepository postRepo;

    public PopularityEtlServiceImpl(JdbcTemplate jdbc,
                                    PopularVideosRunRepository runRepo,
                                    PopularVideosEntryRepository entryRepo,
                                    PostRepository postRepo) {
        this.jdbc = jdbc;
        this.runRepo = runRepo;
        this.entryRepo = entryRepo;
        this.postRepo = postRepo;
    }

    // row holder
    private record PostScoreRow(Long postId, double score) {}

    @Override
    @Transactional
    public void runDailyEtl() {

        // 1) izracunaj top 3 (last 7 days, weighted)
        String sql = """
         with daily as (
                   select
                     post_id,
                     date_trunc('day', viewed_at) as d,
                     count(*) as views
                   from post_view_event
                   where viewed_at >= now() - interval '7 days'
                   group by post_id, date_trunc('day', viewed_at)
                 ),
                 weighted as (
                   select
                     post_id,
                     sum(
                       views * (8 - (now()::date - d::date))   -- juče: 8-1=7, pre 7 dana: 8-7=1
                     ) as score
                   from daily
                   where (now()::date - d::date) between 1 and 7
                   group by post_id
                 )
                 select post_id, score
                 from weighted
                 order by score desc
                 limit 3;
        """;

        List<PostScoreRow> top = jdbc.query(sql, (rs, i) ->
                new PostScoreRow(rs.getLong("post_id"), rs.getDouble("score"))
        );

        // 2) upisi run
        PopularVideosRun run = runRepo.save(new PopularVideosRun(LocalDateTime.now()));

        // 3) upisi entries (rank 1..3)
        int rank = 1;
        for (PostScoreRow row : top) {
            Post post = postRepo.findById(row.postId())
                    .orElseThrow(() -> new IllegalStateException("Post not found for ETL: " + row.postId()));
            entryRepo.save(new PopularVideosEntry(run, post, rank, row.score()));
            rank++;
        }
    }
}