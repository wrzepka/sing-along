package pl.singalong.track;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.singalong.config.ApplicationProperties;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;


public class FileSystemTrackRepositoryTest {
    @TempDir
    Path tempDir;
    private FileSystemTrackRepository repository;

    @BeforeEach
    void setUp(){
        var storage = new ApplicationProperties.Storage(tempDir.toString(), tempDir.resolve("models").toString());
        var props = new ApplicationProperties(storage, null, null);
        repository = new FileSystemTrackRepository(props);
    }

    @Test
    void resolvePathsFailsAndThrowsExceptionWhenVideoIdIsBlankOrNull(){
        assertThrows(IllegalArgumentException.class, () -> repository.resolvePaths(null));
        assertThrows(IllegalArgumentException.class, () -> repository.resolvePaths(""));
        assertThrows(IllegalArgumentException.class, () -> repository.resolvePaths("         "));
    }

    @Test
    void resolvePathsReturnsCorrectObjectWhenVideoIdIsCorrect(){
        String videoId = "dQw4w9WgXcQ";
        Path expectedDir = tempDir.resolve(videoId);
        TrackPaths paths = repository.resolvePaths(videoId);

        assertEquals(videoId, paths.videoId());
        assertEquals(expectedDir, paths.dir());
        assertEquals(expectedDir.resolve("raw.mp3"), paths.rawAudio());
        assertEquals(expectedDir.resolve("instrumental.mp3"), paths.instrumental());
        assertEquals(expectedDir.resolve("vocals.mp3"), paths.vocals());
        assertEquals(expectedDir.resolve("lyrics.lrc"), paths.lyrics());
    }

    @Test
    void isCachedPassWhenTwoFilesExist() throws IOException {
        String videoId = "dQw4w9WgXcQ";
        Path dir = repository.ensureTrackDirectory(videoId);

        assertFalse(repository.isCached(videoId));
        Files.createFile(dir.resolve("instrumental.mp3"));
        assertFalse(repository.isCached(videoId));
        Files.createFile(dir.resolve("vocals.mp3"));
        assertTrue(repository.isCached(videoId));
    }

    @Test
    void ensureTrackDirectoryShouldSuccessfullyCreateDir(){
        String videoId = "dQw4w9WgXcQ";
        Path expectedDir = repository.resolvePaths(videoId).dir();

        Path result = repository.ensureTrackDirectory(videoId);

        assertEquals(expectedDir, result);
        assertTrue(Files.isDirectory(result));
    }

    @Test
    void deleteRawAudioOnlyDeletesRawFile() throws IOException {
        String videoId = "dQw4w9WgXcQ";
        Path dir = tempDir.resolve(videoId);
        Files.createDirectories(dir);
        Path raw = Files.createFile(dir.resolve("raw.mp3"));
        Path instrumental = Files.createFile(dir.resolve("instrumental.mp3"));

        repository.deleteRawAudio(videoId);
        assertTrue(Files.exists(instrumental));
        assertFalse(Files.exists(raw));
    }

    @Test
    void deleteRawAudioDoesNotThrowWhenFileDoesNotExist() {
        String videoId = "dQw4w9WgXcQ";

        assertDoesNotThrow(() -> repository.deleteRawAudio(videoId));
    }

    @Test
    void finalizeSeparatedFilesShouldMoveFilesWithExpectedNamesAndContent() throws IOException {
        String videoId = "dQw4w9WgXcQ";
        Path tempInstrumental = tempDir.resolve("instrumental.mp3");
        Path tempVocal = tempDir.resolve("vocals.mp3");
        Files.writeString(tempInstrumental, "instrumental");
        Files.writeString(tempVocal, "vocals");

        repository.finalizeSeparatedFiles(videoId, tempInstrumental, tempVocal);

        Path expectedDir = tempDir.resolve(videoId);
        assertFalse(Files.exists(tempInstrumental));
        assertFalse(Files.exists(tempVocal));
        assertEquals("instrumental", Files.readString(expectedDir.resolve("instrumental.mp3")));
        assertEquals("vocals", Files.readString(expectedDir.resolve("vocals.mp3")));
    }
}
