package pl.singalong.track;

import java.nio.file.Path;

/**
 * Resolved local filesystem paths for a cached under {@code tracks/{videoId}/}
 *
 * @param videoId YouTube track identifier.
 * @param dir track root directory.
 * @param rawAudio raw downloaded audio track.
 * @param instrumental separated instrumental audio track.
 * @param vocals separated vocals audio track.
 * @param lyrics synchronized {@code .lrc} lyrics file.
 */
public record TrackPaths(
        String videoId,
        Path dir,
        Path rawAudio,
        Path instrumental,
        Path vocals,
        Path lyrics
) {}
