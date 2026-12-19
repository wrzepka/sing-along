package pl.singalong.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(
    Storage storage,
    Cli cli,
    Queue queue
){
    public record Storage(
        String tracksDir,
        String modelsDir
    ){}

    public record Cli(
        String ytDlpPath,
        String ffmpegPath,
        String audioSeparatorPath,
        String separatorModel,
        int downloadTimeoutSeconds,
        int separationTimeoutSeconds
    ){}

    public record Queue(
        int maxTracksPerUser
    ){}
}