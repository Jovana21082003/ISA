package rs.ac.uns.ftn.springsecurityexample.dto;

public class PopularPostResponse {
    private PostResponse post;
    private double score;
    private int rank;

    public PopularPostResponse() {}

    public PopularPostResponse(PostResponse post, double score, int rank) {
        this.post = post;
        this.score = score;
        this.rank = rank;
    }

    public PostResponse getPost() { return post; }
    public double getScore() { return score; }
    public int getRank() { return rank; }

    public void setPost(PostResponse post) { this.post = post; }
    public void setScore(double score) { this.score = score; }
    public void setRank(int rank) { this.rank = rank; }
}