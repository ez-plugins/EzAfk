package com.gyvex.ezafk.zone;

/** Reward multiplier granted to players holding {@code permission}. */
public record PermissionMultiplier(String permission, double multiplier) {
}
