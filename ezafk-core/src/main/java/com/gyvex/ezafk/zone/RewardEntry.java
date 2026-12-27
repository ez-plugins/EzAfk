package com.gyvex.ezafk.zone;

/** One reward a zone can pay out. {@code chance} is a percentage rolled once per interval. */
public record RewardEntry(String type, double chance, double amount, String command,
                          String itemMaterial, int itemAmount) {
}
