package dev.spotifyintegration.media;

import org.polyfrost.mediasession.MediaCommand;
import org.polyfrost.mediasession.MediaFilter;
import org.polyfrost.mediasession.MediaInfo;
import org.polyfrost.mediasession.MediaService;
import org.polyfrost.mediasession.MediaWatcher;
import org.slf4j.Logger;

import java.util.List;

/** Minecraft-independent adapter. Polling, artwork loading and commands run in MediaSession's workers. */
public final class MediaController implements AutoCloseable {
    private final Logger logger;
    private MediaWatcher watcher;
    private String problem;

    public MediaController(Logger logger) { this.logger = logger; }

    public void start(boolean spotifyOnly) {
        try {
            if (!MediaService.INSTANCE.isSupported()) {
                problem = "System media sessions are unavailable on this OS.";
                return;
            }
            watcher = new MediaWatcher();
            setSpotifyOnly(spotifyOnly);
            watcher.acquire();
        } catch (LinkageError | RuntimeException e) {
            problem = "Media backend unavailable. See latest.log for details.";
            logger.warn("Could not start media integration", e);
            close();
        }
    }

    public void setSpotifyOnly(boolean only) {
        if (watcher != null) watcher.setFilter(new MediaFilter(only ? List.of("Spotify") : List.of(), true));
    }

    public MediaInfo current() { return watcher == null ? null : watcher.getCurrent(); }
    public byte[] artwork() { return watcher == null ? null : watcher.getArt(); }
    public String problem() { return problem; }

    public boolean canSend(MediaCommand command) {
        MediaInfo info = current();
        if (info == null) return false;
        return switch (command) {
            case Previous -> info.getCanPrevious();
            case Next -> info.getCanNext();
            case Toggle -> info.getCanToggle() || (info.getPlaying() ? info.getCanPause() : info.getCanPlay());
            case Play -> info.getCanPlay();
            case Pause -> info.getCanPause();
        };
    }

    public void send(MediaCommand command) {
        if (!canSend(command)) return;
        MediaInfo info = current();
        if (info == null) return;
        if (command == MediaCommand.Toggle && !info.getCanToggle()) {
            command = info.getPlaying() ? MediaCommand.Pause : MediaCommand.Play;
        }
        watcher.send(command);
    }

    public void seek(double fraction) {
        MediaInfo info = current();
        if (info != null && info.getCanSeek() && info.getLengthMs() > 0 && Double.isFinite(fraction)) {
            watcher.seek((long) (Math.clamp(fraction, 0, 1) * info.getLengthMs()));
        }
    }

    @Override public void close() {
        if (watcher != null) {
            try { watcher.release(); }
            catch (RuntimeException e) { logger.debug("Media shutdown failed", e); }
            finally { watcher = null; }
        }
    }
}
