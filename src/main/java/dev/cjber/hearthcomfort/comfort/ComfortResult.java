package dev.cjber.hearthcomfort.comfort;

import java.util.List;

/**
 * What a scan found around a player. {@code found} and {@code missing} name the decoration kinds
 * (the path after {@code comfort/} in the block tag) that were and were not within range.
 */
public record ComfortResult(
    int comfort,
    boolean atHome,
    boolean sheltered,
    boolean heated,
    List<String> found,
    List<String> missing) {}
