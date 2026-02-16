package rs.ac.uns.ftn.springsecurityexample.dto;

public class PerformanceComparisonResult {
    private String formatName;
    private double avgSerializationTimeMs;
    private double avgDeserializationTimeMs;
    private double avgMessageSizeBytes;
    private int messageCount;

    public PerformanceComparisonResult() {
    }

    public PerformanceComparisonResult(String formatName, double avgSerializationTimeMs,
                                       double avgDeserializationTimeMs, double avgMessageSizeBytes,
                                       int messageCount) {
        this.formatName = formatName;
        this.avgSerializationTimeMs = avgSerializationTimeMs;
        this.avgDeserializationTimeMs = avgDeserializationTimeMs;
        this.avgMessageSizeBytes = avgMessageSizeBytes;
        this.messageCount = messageCount;
    }

    public String getFormatName() {
        return formatName;
    }

    public void setFormatName(String formatName) {
        this.formatName = formatName;
    }

    public double getAvgSerializationTimeMs() {
        return avgSerializationTimeMs;
    }

    public void setAvgSerializationTimeMs(double avgSerializationTimeMs) {
        this.avgSerializationTimeMs = avgSerializationTimeMs;
    }

    public double getAvgDeserializationTimeMs() {
        return avgDeserializationTimeMs;
    }

    public void setAvgDeserializationTimeMs(double avgDeserializationTimeMs) {
        this.avgDeserializationTimeMs = avgDeserializationTimeMs;
    }

    public double getAvgMessageSizeBytes() {
        return avgMessageSizeBytes;
    }

    public void setAvgMessageSizeBytes(double avgMessageSizeBytes) {
        this.avgMessageSizeBytes = avgMessageSizeBytes;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    @Override
    public String toString() {
        return "PerformanceComparisonResult{" +
                "formatName='" + formatName + '\'' +
                ", avgSerializationTimeMs=" + avgSerializationTimeMs +
                ", avgDeserializationTimeMs=" + avgDeserializationTimeMs +
                ", avgMessageSizeBytes=" + avgMessageSizeBytes +
                ", messageCount=" + messageCount +
                '}';
    }
}

