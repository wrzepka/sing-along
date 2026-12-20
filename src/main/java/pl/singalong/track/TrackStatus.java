package pl.singalong.track;

/**
 * Processing lifecycle states for a track inside the audio separation pipeline.
 */
public enum TrackStatus {
    QUEUED_DOWNLOAD,
    DOWNLOADING,
    QUEUED_SEPARATION,
    SEPARATING,
    READY,
    FAILED
}
