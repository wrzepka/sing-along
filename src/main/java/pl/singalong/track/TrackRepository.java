package pl.singalong.track;

import java.nio.file.Path;

/**
 * Provides contract for any used repository track implementation.
 */
public interface TrackRepository {
    /**
     * Creates {@code TrackPaths}, used for simple files access.
     * @param videoId YouTube identifier of a track.
     * @return new {@code TrackPaths} object.
     * @throws IllegalArgumentException if {@code videoId} is invalid/blank/nullish.
     */
    TrackPaths resolvePaths(String videoId);

    /**
     * Checks, if {@code videoId} track is already locally processed.
     * @param videoId YouTube identifier of a track.
     * @return {@code true}, if {@code instrumental.mp3} and {@code vocals.mp3} exist, {@code false} otherwise.
     */
    boolean isCached(String videoId);

    /**
     * Ensures the cache directory for the given track exists, creating it if necessary.
     *
     * @param videoId YouTube identifier of a track.
     * @return path to the track's cache directory
     * @throws IllegalArgumentException if {@code videoId} is invalid or escapes the tracks root
     * @throws java.io.UncheckedIOException if the directory cannot be created
     */
    Path ensureTrackDirectory(String videoId);

    /**
     * Deletes {@code raw.mp3} file, usually after successful processing.
     *
     * @param videoId YouTube identifier of a track.
     * @throws java.io.UncheckedIOException if deleting the file fails due to an I/O error.
     */
    void deleteRawAudio(String videoId);

    /**
     * Moves separated audio files into the track's cache directory, replacing existing files.
     * Creates the target directory if it does not already exist.
     *
     * @param videoId valid YouTube video identifier
     * @param generatedInstrumental path to the temporary instrumental audio file
     * @param generatedVocals path to the temporary vocals audio file
     * @throws java.io.UncheckedIOException if moving either file fails
     */
    void finalizeSeparatedFiles(String videoId, Path generatedInstrumental, Path generatedVocals);
}
