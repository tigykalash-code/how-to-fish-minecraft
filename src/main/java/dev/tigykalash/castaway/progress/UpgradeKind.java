package dev.tigykalash.castaway.progress;

public enum UpgradeKind {
    ROD("удочка", "Удочка", 18),
    REEL("катушка", "Катушка", 22),
    LINE("леска", "Леска", 16);

    public static final int MAX_LEVEL = 3;

    private final String commandName;
    private final String displayName;
    private final int baseCost;

    UpgradeKind(String commandName, String displayName, int baseCost) {
        this.commandName = commandName;
        this.displayName = displayName;
        this.baseCost = baseCost;
    }

    public String commandName() {
        return commandName;
    }

    public String displayName() {
        return displayName;
    }

    public int nextUpgradeCost(int currentLevel) {
        if (currentLevel < 0 || currentLevel >= MAX_LEVEL) {
            throw new IllegalArgumentException("No further upgrade is available.");
        }
        return baseCost * (currentLevel + 1);
    }
}
