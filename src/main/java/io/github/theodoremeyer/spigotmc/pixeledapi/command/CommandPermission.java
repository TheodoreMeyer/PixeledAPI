package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import io.github.theodoremeyer.spigotmc.pixeledapi.rank.Rank;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class CommandPermission {

    private final String node;
    private final Rank rank;
    private final List<SenderType> allowedSenders;

    public CommandPermission(
            String node,
            Rank rank,
            SenderType... allowedSenders
    ) {
        this.node = node == null ? "" : node.trim();
        this.rank = Objects.requireNonNullElse(rank, Rank.GUEST);

        this.allowedSenders =
                allowedSenders == null || allowedSenders.length == 0
                        ? List.of(SenderType.ANY)
                        : List.copyOf(Arrays.asList(allowedSenders));
    }

    public static CommandPermission unrestricted() {
        return new CommandPermission(
                "",
                Rank.GUEST,
                SenderType.ANY
        );
    }

    public String getNode() {
        return node;
    }

    public Rank getRank() {
        return rank;
    }

    public List<SenderType> getAllowedSenders() {
        return allowedSenders;
    }
}