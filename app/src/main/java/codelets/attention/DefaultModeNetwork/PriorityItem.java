package codelets.attention.DefaultModeNetwork;

/**
 *
 * @author Francisco
 */
public class PriorityItem {
    private String features;
    private float defaultThreshold;
    private String label; // feedCow, feedAgent, energy, etc.

    public PriorityItem(String features, float defaultThreshold, String label) {
        this.features = features;
        this.defaultThreshold = defaultThreshold;
        this.label = label;
    }

    public String getFeature() { return features; }
    public float getDefaultThreshold() { return defaultThreshold; }
    public void setDefaultThreshold(float v) { this.defaultThreshold = v; }

    public String getLabel() { return label; }
}
