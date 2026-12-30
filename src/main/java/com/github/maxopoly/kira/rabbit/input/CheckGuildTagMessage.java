package com.github.maxopoly.kira.rabbit.input;

import com.github.maxopoly.kira.KiraMain;
import com.github.maxopoly.kira.rabbit.MinecraftRabbitGateway;
import com.github.maxopoly.kira.rabbit.RabbitInputSupplier;
import com.github.maxopoly.kira.user.KiraUser;
import java.util.UUID;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.ErrorResponse;
import org.json.JSONObject;

public class CheckGuildTagMessage extends RabbitMessage {

    public CheckGuildTagMessage() {
        super("checkguildtag");
    }

    @Override
    public void handle(JSONObject json, RabbitInputSupplier supplier) {
        String server = json.getString("server");
        UUID uuid = UUID.fromString(json.getString("uuid"));
        KiraMain kira = KiraMain.getInstance();
        MinecraftRabbitGateway gateway = kira.getMCRabbitGateway();
        KiraUser linked = kira.getUserManager().getUserByIngameUUID(uuid);
        if (linked == null || !linked.hasDiscord() || !uuid.equals(linked.getIngameUUID())) {
            gateway.sendGuildTag(server, uuid, false);
            return;
        }

        long discordId = linked.getDiscordID();
        kira.getJDA().retrieveUserById(discordId).useCache(false).queue(user -> {
            User.PrimaryGuild guild = user.getPrimaryGuild();
            boolean eligible = guild != null && guild.isIdentityEnabled()
                && guild.getIdLong() == kira.getConfig().getServerID()
                && linked.getDiscordID() == discordId && uuid.equals(linked.getIngameUUID());
            gateway.sendGuildTag(server, uuid, eligible);
        }, error -> {
            if (error instanceof ErrorResponseException ex && ex.getErrorResponse() == ErrorResponse.UNKNOWN_USER) {
                gateway.sendGuildTag(server, uuid, false);
                return;
            }
            kira.getLogger().warn("Could not check Discord guild tag for {}", uuid, error);
            gateway.sendGuildTag(server, uuid, null);
        });
    }
}
