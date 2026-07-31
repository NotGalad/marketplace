package com.cursedfate.marketplace.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;

/**
 * Handles API calls to CurseForge and addon registry.
 */
public class CurseForgeAPI {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String CURSEFORGE_API = "https://api.curseforge.com/v1/mods";
    private static final Gson GSON = new Gson();
    
    // You need to get an API key from https://console.curseforge.com/
    // For now, this is a placeholder - users should configure this
    private static String apiKey = "";
    
    public static void setApiKey(String key) {
        apiKey = key;
    }
    
    /**
     * Fetches addon information from CurseForge API using project ID.
     */
    public static CompletableFuture<JsonObject> getModInfo(int projectId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(CURSEFORGE_API + "/" + projectId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                if (!apiKey.isEmpty()) {
                    conn.setRequestProperty("X-API-Key", apiKey);
                }
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();
                return json.getAsJsonObject("data");
            } catch (Exception e) {
                LOGGER.error("Failed to fetch mod info for project {}: {}", projectId, e.getMessage());
                return null;
            }
        });
    }
    
    /**
     * Downloads a file from URL to the mods directory.
     */
    public static CompletableFuture<Boolean> downloadFile(String downloadUrl, String fileName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path modsDir = Minecraft.getInstance().gameDirectory.toPath().resolve("mods");
                if (!Files.exists(modsDir)) {
                    Files.createDirectories(modsDir);
                }
                
                Path destPath = modsDir.resolve(fileName);
                
                URL url = new URL(downloadUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(30000);
                
                Files.copy(conn.getInputStream(), destPath, StandardCopyOption.REPLACE_EXISTING);
                
                LOGGER.info("Successfully downloaded {} to mods directory", fileName);
                return true;
            } catch (Exception e) {
                LOGGER.error("Failed to download file: {}", e.getMessage());
                return false;
            }
        });
    }
    
    /**
     * Checks if an addon file exists in the mods directory.
     */
    public static boolean isAddonInstalled(String fileName) {
        Path modsDir = Minecraft.getInstance().gameDirectory.toPath().resolve("mods");
        Path addonPath = modsDir.resolve(fileName);
        return Files.exists(addonPath);
    }
    
    /**
     * Fetches the addon registry from a GitHub raw URL or other source.
     */
    public static CompletableFuture<String> fetchRegistryJson(String registryUrl) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                URL url = new URL(registryUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                return response.toString();
            } catch (Exception e) {
                LOGGER.error("Failed to fetch registry: {}", e.getMessage());
                return null;
            }
        });
    }
}
