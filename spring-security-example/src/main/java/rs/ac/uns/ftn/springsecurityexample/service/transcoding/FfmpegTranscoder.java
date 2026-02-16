package rs.ac.uns.ftn.springsecurityexample.service.transcoding;

import org.springframework.stereotype.Service;
import java.io.File;
import java.util.List;

@Service
public class FfmpegTranscoder {

    public void transcodeToMp4_480p(String inputPath, String outputPath) throws Exception {
        List<String> cmd = List.of(
                "ffmpeg",
                "-y",
                "-i", inputPath,
                "-vf", "scale=-2:480",
                "-c:v", "libx264",
                "-preset", "veryfast",
                "-crf", "23",
                "-c:a", "aac",
                "-b:a", "128k",
                outputPath
        );

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File("ffmpeg-transcoding.log")));

        Process p = pb.start();
        int exit = p.waitFor();
        if (exit != 0) {
            throw new RuntimeException("FFmpeg failed with exit code: " + exit);
        }
    }
}