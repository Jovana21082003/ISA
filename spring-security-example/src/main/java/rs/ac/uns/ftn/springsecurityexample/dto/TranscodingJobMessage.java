package rs.ac.uns.ftn.springsecurityexample.dto;

public class TranscodingJobMessage {
    private Long taskId;
    private Long postId;
    private String inputPath;
    private String preset;

    public TranscodingJobMessage() {}

    public TranscodingJobMessage(Long taskId, Long postId, String inputPath) {
        this.taskId = taskId;
        this.postId = postId;
        this.inputPath = inputPath;
    }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public String getInputPath() { return inputPath; }
    public void setInputPath(String inputPath) { this.inputPath = inputPath; }

}