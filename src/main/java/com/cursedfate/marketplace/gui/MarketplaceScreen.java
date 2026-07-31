package com.cursedfate.marketplace.gui;

import com.cursedfate.marketplace.api.CurseForgeAPI;
import com.cursedfate.marketplace.data.AddonEntry;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Main marketplace screen that displays addons and allows installation.
 */
public class MarketplaceScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String REGISTRY_URL = "https://raw.githubusercontent.com/yourusername/cursed-fate-addons/main/addons.json";
    
    private List<AddonEntry> addons = new ArrayList<>();
    private AddonEntry selectedAddon;
    private int selectedIndex = -1;
    
    // UI Components
    private Button installButton;
    private Button closeButton;
    
    // Scroll handling for addon list
    private double scrollAmount = 0;
    private int listWidth = 200;
    private int itemHeight = 50;
    
    public MarketplaceScreen() {
        super(Component.literal("Cursed Fate Marketplace"));
    }
    
    /**
     * Opens the marketplace screen.
     */
    public static void openMarketplace() {
        Minecraft.getInstance().setScreen(new MarketplaceScreen());
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Load addons from registry
        loadAddons();
        
        // Close button
        closeButton = Button.builder(Component.literal("Close"), btn -> {
            Minecraft.getInstance().setScreen(null);
            Minecraft.getInstance().player.closeContainer();
        }).bounds(this.width / 2 + 150, this.height - 30, 80, 20).build();
        this.addRenderableWidget(closeButton);
        
        // Install/Update button (initially disabled until addon selected)
        installButton = Button.builder(Component.literal("Select an Addon"), btn -> {
            if (selectedAddon != null) {
                installAddon(selectedAddon);
            }
        }).bounds(this.width / 2 - 50, this.height - 30, 100, 20).build();
        installButton.active = false;
        this.addRenderableWidget(installButton);
    }
    
    private void loadAddons() {
        CurseForgeAPI.fetchRegistryJson(REGISTRY_URL).thenAccept(jsonStr -> {
            if (jsonStr != null) {
                try {
                    Gson gson = new Gson();
                    var registry = gson.fromJson(jsonStr, com.cursedfate.marketplace.data.AddonRegistry.class);
                    if (registry != null && registry.getAddons() != null) {
                        addons = registry.getAddons();
                        
                        // Fetch additional data from CurseForge API for each addon
                        for (AddonEntry addon : addons) {
                            fetchCurseForgeData(addon);
                        }
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to parse addon registry: {}", e.getMessage());
                }
            }
        });
    }
    
    private void fetchCurseForgeData(AddonEntry addon) {
        if (addon.getCurseforgeProjectId() > 0) {
            CurseForgeAPI.getModInfo(addon.getCurseforgeProjectId()).thenAccept(data -> {
                if (data != null) {
                    // Update addon with CurseForge data
                    // This would extract thumbnail, description, download count, etc.
                    // For now, we use the data from the registry JSON
                }
            });
        }
    }
    
    private void installAddon(AddonEntry addon) {
        if (addon.getDownloadUrl() != null && !addon.getDownloadUrl().isEmpty()) {
            String fileName = addon.getFileName();
            if (fileName == null || fileName.isEmpty()) {
                fileName = "addon-" + addon.getId() + ".jar";
            }
            
            CurseForgeAPI.downloadFile(addon.getDownloadUrl(), fileName).thenAccept(success -> {
                if (success) {
                    updateInstallButton();
                }
            });
        }
    }
    
    private void updateInstallButton() {
        if (selectedAddon != null) {
            boolean installed = CurseForgeAPI.isAddonInstalled(selectedAddon.getFileName());
            if (installed) {
                installButton.setMessage(Component.literal("Update"));
            } else {
                installButton.setMessage(Component.literal("Install"));
            }
        }
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        
        // Title
        guiGraphics.drawCenteredString(this.font, Component.literal("Cursed Fate Marketplace"), 
            this.width / 2, 20, 0xFFFFFF);
        
        // Draw addon list panel (left side)
        drawAddonList(guiGraphics, mouseX, mouseY);
        
        // Draw addon details panel (right side)
        drawAddonDetails(guiGraphics);
        
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }
    
    private void drawAddonList(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int listX = 10;
        int listY = 50;
        int listHeight = this.height - 80;
        
        // Background for list
        guiGraphics.fill(listX, listY, listX + listWidth, listY + listHeight, 0x88000000);
        
        // Draw addon entries
        int yOffset = (int)scrollAmount;
        for (int i = 0; i < addons.size(); i++) {
            AddonEntry addon = addons.get(i);
            int y = listY + (i * itemHeight) + yOffset;
            
            if (y + itemHeight < listY || y > listY + listHeight) {
                continue; // Skip items outside visible area
            }
            
            // Highlight selected item
            if (i == selectedIndex) {
                guiGraphics.fill(listX, y, listX + listWidth, y + itemHeight, 0x66FFFFFF);
            }
            
            // Draw addon name
            guiGraphics.drawString(this.font, addon.getName(), listX + 5, y + 5, 0xFFFFFF);
            guiGraphics.drawString(this.font, "by " + addon.getAuthor(), listX + 5, y + 20, 0xAAAAAA);
            guiGraphics.drawString(this.font, "v" + addon.getLatestVersion(), listX + 5, y + 35, 0x888888);
        }
        
        // Scroll bar
        int scrollbarX = listX + listWidth - 5;
        int scrollbarHeight = Math.max(20, (listHeight * listHeight) / (addons.size() * itemHeight));
        int scrollbarY = listY + (int)((scrollAmount / (addons.size() * itemHeight - listHeight + listHeight)) * (listHeight - scrollbarHeight));
        guiGraphics.fill(scrollbarX, scrollbarY, scrollbarX + 5, scrollbarY + scrollbarHeight, 0xFFFFFFFF);
    }
    
    private void drawAddonDetails(GuiGraphics guiGraphics) {
        if (selectedAddon == null) {
            return;
        }
        
        int detailsX = listWidth + 20;
        int detailsY = 50;
        int detailsWidth = this.width - detailsX - 20;
        int detailsHeight = this.height - 80;
        
        // Background for details
        guiGraphics.fill(detailsX, detailsY, detailsX + detailsWidth, detailsY + detailsHeight, 0x88000000);
        
        // Thumbnail (if available)
        if (selectedAddon.getThumbnailUrl() != null) {
            // Note: Actual texture loading would require more complex implementation
            guiGraphics.fill(detailsX + 10, detailsY + 10, detailsX + 70, detailsY + 70, 0x444444);
        }
        
        // Addon name
        guiGraphics.drawString(this.font, selectedAddon.getName(), detailsX + 80, detailsY + 10, 0xFFFF00);
        guiGraphics.drawString(this.font, "by " + selectedAddon.getAuthor(), detailsX + 80, detailsY + 25, 0xAAAAAA);
        
        // Description
        guiGraphics.drawString(this.font, selectedAddon.getDescription(), detailsX + 10, detailsY + 90, 0xDDDDDD);
        
        // Stats
        guiGraphics.drawString(this.font, "Downloads: " + selectedAddon.getDownloadCount(), detailsX + 10, detailsY + 130, 0x888888);
        guiGraphics.drawString(this.font, "Version: " + selectedAddon.getLatestVersion(), detailsX + 10, detailsY + 145, 0x888888);
        guiGraphics.drawString(this.font, "Updated: " + selectedAddon.getUpdatedDate(), detailsX + 10, detailsY + 160, 0x888888);
        guiGraphics.drawString(this.font, "Size: " + selectedAddon.getFileSize(), detailsX + 10, detailsY + 175, 0x888888);
        
        // Installation status
        boolean installed = CurseForgeAPI.isAddonInstalled(selectedAddon.getFileName());
        String status = installed ? "Status: Installed" : "Status: Not Installed";
        guiGraphics.drawString(this.font, status, detailsX + 10, detailsY + 200, installed ? 0x00FF00 : 0xFF0000);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check if clicked on addon list
        int listX = 10;
        int listY = 50;
        int listHeight = this.height - 80;
        
        if (mouseX >= listX && mouseX <= listX + listWidth && 
            mouseY >= listY && mouseY <= listY + listHeight) {
            
            int index = (int)((mouseY - listY - scrollAmount) / itemHeight);
            if (index >= 0 && index < addons.size()) {
                selectedIndex = index;
                selectedAddon = addons.get(index);
                updateInstallButton();
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, addons.size() * itemHeight - (this.height - 80));
        scrollAmount = Math.max(0, Math.min(maxScroll, scrollAmount - delta * 20));
        return true;
    }
}
