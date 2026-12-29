package com.goosker.compass.network;

/** Actual Forgotten Graves placement (not the vanilla death location). */
public record GraveRecord(String dimension, int x, int y, int z, long createdAt) {}
