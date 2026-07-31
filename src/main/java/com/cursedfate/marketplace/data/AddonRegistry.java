package com.cursedfate.marketplace.data;

import java.util.List;

/**
 * Represents the addon registry loaded from JSON.
 */
public class AddonRegistry {
    private int registryVersion;
    private List<AddonEntry> addons;
    
    public AddonRegistry() {}
    
    public int getRegistryVersion() { return registryVersion; }
    public void setRegistryVersion(int registryVersion) { this.registryVersion = registryVersion; }
    
    public List<AddonEntry> getAddons() { return addons; }
    public void setAddons(List<AddonEntry> addons) { this.addons = addons; }
}
