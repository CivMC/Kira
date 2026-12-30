package com.github.maxopoly.kira.rabbit;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import org.json.JSONObject;

import com.github.maxopoly.kira.relay.GroupChat;
import com.github.maxopoly.kira.user.KiraUser;

public class MinecraftRabbitGateway {

	private RabbitHandler rabbit;

	public MinecraftRabbitGateway(RabbitHandler rabbit) {
		this.rabbit = rabbit;
	}

	public void requestRelayCreation(String server, KiraUser sender, String name, TextChannel channel) {
		JSONObject json = new JSONObject();
		json.put("group", name);
		json.put("sender", sender.getIngameUUID().toString());
		json.put("channelID", channel.getId());
		json.put("guildID", channel.getGuild().getId());
		rabbit.sendMessage( server, "requestrelaycreation", json);
	}

	public void sendGroupChatMessage(String server, KiraUser sender, GroupChat chat, String msg) {
		JSONObject json = new JSONObject();
		json.put("group", chat.getName());
		json.put("sender", sender.getIngameUUID().toString());
		json.put("message", msg);
		rabbit.sendMessage(server, "sendgroupmessage", json);
	}

	public void sendMessage(String server, UUID receiver, String msg) {
		JSONObject json = new JSONObject();
		json.put("receiver", receiver.toString());
		json.put("message", msg);
		rabbit.sendMessage(server, "sendmessage", json);
	}

    public void sendGuildTag(String server, UUID uuid, Boolean eligible) {
        JSONObject json = new JSONObject();
        json.put("uuid", uuid.toString());
        json.put("eligible", eligible == null ? JSONObject.NULL : eligible);
        rabbit.sendMessage(server, "guildtag", json);
    }

    public void sendPatreon(String server, Map<UUID, String> tiers, Duration ttl) {
        JSONObject json = new JSONObject();
        for (Map.Entry<UUID, String> entry : tiers.entrySet()) {
            json.put(entry.getKey().toString(), entry.getValue());
        }
        rabbit.sendMessage(server, "patreontiers", json, ttl);
    }
}
