package rs.ac.uns.ftn.springsecurityexample.service.transcoding;

import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class FfmpegHlsTranscoder {

    public void transcodeToHls720p(String inputMp4Path, String outputDir) throws Exception {
        File out = new File(outputDir);
        if (!out.exists() && !out.mkdirs()) {
            throw new IllegalStateException("Cannot create HLS output dir: " + outputDir);
        }

        String master = new File(out, "master.m3u8").getAbsolutePath();
        String segments = new File(out, "seg_%04d.ts").getAbsolutePath();

        List<String> cmd = List.of(
                "ffmpeg",
                "-y",
                "-i", inputMp4Path,
                "-vf", "scale=-2:720",
                "-c:v", "libx264",
                "-preset", "veryfast",
                "-crf", "23",
                "-g", "60",
                "-keyint_min", "60",
                "-sc_threshold", "0",
                "-c:a", "aac",
                "-b:a", "128k",
                "-hls_time", "2",
                "-hls_playlist_type", "vod",
                "-hls_segment_filename", segments,
                master
        );

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File("ffmpeg-hls.log")));

        Process p = pb.start();
        int exit = p.waitFor();
        if (exit != 0) {
            throw new RuntimeException("FFmpeg HLS failed, exit code=" + exit);
        }
    }

    public long probeDurationSeconds(String inputMp4Path) throws Exception {
        List<String> cmd = List.of(
                "ffprobe",
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                inputMp4Path
        );

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        String out = new String(p.getInputStream().readAllBytes()).trim();
        int exit = p.waitFor();
        if (exit != 0 || out.isBlank()) {
            throw new RuntimeException("ffprobe failed: " + out);
        }

        double seconds = Double.parseDouble(out);
        return (long) Math.floor(seconds);
    }
}