package com.github.ginafro1.videoutility.feature.downloader;

import com.github.ginafro1.videoutility.VideoUtility;
import com.github.ginafro1.videoutility.config.VUConfig;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class VidDownloader {

    public static File binaryLocation = null;
    public static File vidCacheLocation = new File(VUConfig.configDir, "videos");

    public static String download(String url) {
        ensureYTDLPExists();
        if (binaryLocation == null || !binaryLocation.exists()) {
            return "[VU] Failed to Download Video, Reason: Missing or Corrupted yt-dlp Binary";
        }
        if (!vidCacheLocation.exists()) {
            vidCacheLocation.mkdirs();
        }

        File binDir = new File(VUConfig.configDir, "bin");

        List<String> command = new ArrayList<>();
        command.add(binaryLocation.getAbsolutePath());
        command.add(url);
        command.add("--output");
        command.add("%(id)s");
        command.add("--retries");
        command.add("10");
        command.add("--ffmpeg-location");
        command.add(binDir.getAbsolutePath());

        long startTime = System.currentTimeMillis();

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(vidCacheLocation);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                Pattern percentPattern = Pattern.compile("([0-9.]+)%");
                Pattern etaPattern = Pattern.compile("ETA\\s+([0-9:]+)");

                while ((line = reader.readLine()) != null) {
                    VideoUtility.logger.info(line);

                    if (line.startsWith("[download]") && line.contains("%")) {
                        Matcher pctMatcher = percentPattern.matcher(line);
                        Matcher etaMatcher = etaPattern.matcher(line);

                        if (pctMatcher.find() && etaMatcher.find()) {
                            try {
                                float progress = Float.parseFloat(pctMatcher.group(1));
                                String etaStr = etaMatcher.group(1);
                                long etaInSeconds = parseEta(etaStr);

                                VideoUtility.logger.info(
                                        "Progress: " + progress + "% | ETA: " + etaInSeconds + "s"
                                );
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }

            int exitCode = process.waitFor();
            long elapsedTimeMs = System.currentTimeMillis() - startTime;
            long secs = (elapsedTimeMs / 1000) % 60;
            long mins = (elapsedTimeMs / (1000 * 60)) % 60;
            String elapsedTimeStr = mins > 0 ? mins + "m " + secs + "s" : secs + "s";

            if (exitCode == 0) {
                return "[VU] Successfully Downloaded Video in " + elapsedTimeStr;
            } else {
                return "[VU] Error during download: yt-dlp exited with code " + exitCode;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "[VU] Error during download: " + e.getMessage();
        }
    }

    private static long parseEta(String etaStr) {
        try {
            String[] parts = etaStr.split(":");
            if (parts.length == 1) {
                return Long.parseLong(parts[0]);
            } else if (parts.length == 2) {
                return Long.parseLong(parts[0]) * 60 + Long.parseLong(parts[1]);
            } else if (parts.length == 3) {
                return Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60 + Long.parseLong(parts[2]);
            }
        } catch (NumberFormatException ignored) {}
        return 0;
    }

    public static void ensureYTDLPExists() {
        String os = System.getProperty("os.name").toLowerCase();
        File binDir = new File(VUConfig.configDir, "bin");
        if (!binDir.exists()) binDir.mkdirs();

        String ytDlpName;
        String ytDlpUrl;

        if (os.contains("win")) {
            ytDlpName = "yt-dlp.exe";
            ytDlpUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp.exe";
        } else if (os.contains("mac")) {
            ytDlpName = "yt-dlp_macos";
            ytDlpUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp_macos";
        } else {
            ytDlpName = "yt-dlp";
            ytDlpUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp";
        }

        File ytDlpDest = new File(binDir, ytDlpName);
        binaryLocation = ytDlpDest;

        if (!ytDlpDest.exists()) {
            VideoUtility.logger.info("Downloading yt-dlp binary to: " + ytDlpDest.getAbsolutePath());
            try (InputStream in = new URL(ytDlpUrl).openStream()) {
                Files.copy(in, ytDlpDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (!os.contains("win")) {
                    ytDlpDest.setExecutable(true);
                }
            } catch (IOException e) {
                System.err.println("Failed to download yt-dlp binary:");
                e.printStackTrace();
            }
        }

        String ffmpegName = os.contains("win") ? "ffmpeg.exe" : "ffmpeg";
        File ffmpegDest = new File(binDir, ffmpegName);

        if (!ffmpegDest.exists()) {
            String ffmpegUrl;
            if (os.contains("win")) {
                ffmpegUrl = "https://github.com/ffbinaries/ffbinaries-prebuilt/releases/download/v6.1/ffmpeg-6.1-win-64.zip";
            } else if (os.contains("mac")) {
                ffmpegUrl = "https://github.com/ffbinaries/ffbinaries-prebuilt/releases/download/v6.1/ffmpeg-6.1-macos-64.zip";
            } else {
                ffmpegUrl = "https://github.com/ffbinaries/ffbinaries-prebuilt/releases/download/v6.1/ffmpeg-6.1-linux-64.zip";
            }

            VideoUtility.logger.info("Downloading and extracting FFmpeg static binary to: " + ffmpegDest.getAbsolutePath());
            try (ZipInputStream zis = new ZipInputStream(new URL(ffmpegUrl).openStream())) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    String entryName = entry.getName().toLowerCase();
                    if (!entry.isDirectory() && (entryName.endsWith("ffmpeg.exe") || entryName.endsWith("ffmpeg"))) {
                        Files.copy(zis, ffmpegDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        if (!os.contains("win")) {
                            ffmpegDest.setExecutable(true);
                        }
                        zis.closeEntry();
                        break;
                    }
                    zis.closeEntry();
                }
            } catch (IOException e) {
                System.err.println("Failed to download or extract FFmpeg binary:");
                e.printStackTrace();
            }
        }
    }
}