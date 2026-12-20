package pl.singalong.track;

import org.springframework.stereotype.Repository;
import pl.singalong.config.ApplicationProperties;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Filesystem-based {@link TrackRepository} storing cached tracks under a configured root directory.
 */
@Repository
public class FileSystemTrackRepository implements TrackRepository {
    private static final String RAW_AUDIO_FILE = "raw.mp3";
    private static final String INSTRUMENTAL_FILE = "instrumental.mp3";
    private static final String VOCALS_FILE = "vocals.mp3";
    private static final String LYRICS_FILE = "lyrics.lrc";
    private final Path tracksRoot;

    public FileSystemTrackRepository(ApplicationProperties properties) {
        this.tracksRoot = Path.of(properties.storage().tracksDir()).toAbsolutePath().normalize();
    }

    @Override
    public TrackPaths resolvePaths(String videoId) {
        if (videoId == null || videoId.isBlank()) {
            throw new IllegalArgumentException("videoId cannot be blank/nullish");
        }

        Path directory = tracksRoot.resolve(videoId).normalize();
        if (!directory.startsWith(tracksRoot)) {
            throw new IllegalArgumentException("Invalid videoId: " + videoId);
        }

        return new TrackPaths(
                videoId,
                directory,
                directory.resolve(RAW_AUDIO_FILE),
                directory.resolve(INSTRUMENTAL_FILE),
                directory.resolve(VOCALS_FILE),
                directory.resolve(LYRICS_FILE)
        );
    }

    @Override
    public boolean isCached(String videoId) {
        TrackPaths paths = resolvePaths(videoId);
        return Files.isRegularFile(paths.instrumental()) && Files.isRegularFile(paths.vocals());
    }

    @Override
    public Path ensureTrackDirectory(String videoId) {
        Path directory = resolvePaths(videoId).dir();

        try {
            Files.createDirectories(directory);
            return directory;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create track directory: " + directory, e);
        }
    }

    @Override
    public void deleteRawAudio(String videoId) {
        try {
            Files.deleteIfExists(resolvePaths(videoId).rawAudio());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete `raw.mp3` for: " + videoId, e);
        }
    }

    @Override
    public void finalizeSeparatedFiles(String videoId, Path generatedInstrumental, Path generatedVocals) {
        ensureTrackDirectory(videoId);
        TrackPaths paths = resolvePaths(videoId);

        try {
            Files.move(generatedInstrumental, paths.instrumental(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(generatedVocals, paths.vocals(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to move result files for: " + videoId, e);
        }
    }
}
