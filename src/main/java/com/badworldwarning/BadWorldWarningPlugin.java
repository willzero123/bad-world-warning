/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2026, willzero123 <willzerodev@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 */
package com.badworldwarning;

import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EnumID;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldType;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.WorldListLoad;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.WorldsFetch;
import net.runelite.client.game.WorldService;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;
import net.runelite.http.api.worlds.World;
import net.runelite.http.api.worlds.WorldRegion;
import net.runelite.http.api.worlds.WorldResult;

@Slf4j
@PluginDescriptor(
	name = "Bad World Warning",
	description = "Warns you when you're on a bad world (by region, activity, custom list, or population)",
	tags = {"world", "worlds", "region", "regions", "location", "locations", "population", "warning", "ping"}
)
public class BadWorldWarningPlugin extends Plugin
{
	private static final int LOCATION_US_WEST = -73;
	private static final int LOCATION_US_EAST = -42;

	private static final Splitter WORLD_SPLITTER = Splitter.onPattern("[,\\s]+").omitEmptyStrings();

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private WorldService worldService;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private BadWorldWarningOverlay overlay;

	@Inject
	private BadWorldWarningConfig config;

	@Getter(AccessLevel.PACKAGE)
	@Nullable
	private String badWorldReason;

	private int lastChatWorld;
	private long lastChatTime;

	@Nullable
	private WorldResult worlds;

	private Map<Integer, Integer> switcherPlayerCounts = Collections.emptyMap();

	@Override
	protected void startUp()
	{
		overlay.updateConfig();
		overlayManager.add(overlay);
		clientThread.invoke(this::checkWorld);
		executor.execute(() ->
		{
			WorldResult worldResult = worldService.getWorlds();
			clientThread.invoke(() ->
			{
				worlds = worldResult;
				checkWorld();
			});
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		badWorldReason = null;
		lastChatWorld = 0;
		lastChatTime = 0;
		worlds = null;
		switcherPlayerCounts = Collections.emptyMap();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			checkWorld();
		}
		else if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			badWorldReason = null;
			lastChatWorld = 0;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (badWorldReason == null || !config.chatMessage() || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || Strings.isNullOrEmpty(localPlayer.getName()))
		{
			return;
		}

		int worldId = client.getWorld();
		long now = System.nanoTime();
		if (lastChatWorld == worldId)
		{
			int minutes = config.chatRepeatMinutes();
			if (minutes <= 0 || now - lastChatTime < TimeUnit.MINUTES.toNanos(minutes))
			{
				return;
			}
		}

		ChatMessageBuilder message = new ChatMessageBuilder()
			.append(ChatColorType.HIGHLIGHT)
			.append("Bad world warning (W" + worldId + ")");
		if (config.showReasons())
		{
			message.append(ChatColorType.NORMAL).append(" - " + badWorldReason);
		}

		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.CONSOLE)
			.runeLiteFormattedMessage(message.build())
			.build());
		lastChatWorld = worldId;
		lastChatTime = now;
	}

	@Subscribe
	public void onWorldsFetch(WorldsFetch event)
	{
		clientThread.invoke(() ->
		{
			worlds = event.getWorldResult();
			switcherPlayerCounts = Collections.emptyMap();
			checkWorld();
		});
	}

	@Subscribe
	public void onWorldListLoad(WorldListLoad event)
	{
		Map<Integer, Integer> playerCounts = new HashMap<>();
		for (net.runelite.api.World world : event.getWorlds())
		{
			playerCounts.put(world.getId(), world.getPlayerCount());
		}

		switcherPlayerCounts = playerCounts;
		checkWorld();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!BadWorldWarningConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		overlay.updateConfig();
		clientThread.invoke(this::checkWorld);
	}

	private void checkWorld()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			badWorldReason = null;
			return;
		}

		int worldId = client.getWorld();
		EnumSet<WorldType> worldTypes = client.getWorldType();
		World world = findWorld(worldId);
		String activity = world == null ? "" : Strings.nullToEmpty(world.getActivity());
		List<String> reasons = new ArrayList<>();

		if (isBadWorld(worldId))
		{
			reasons.add("Bad world list");
		}

		String uncheckedRegion = world == null ? null : uncheckedRegionName(world);
		if (uncheckedRegion != null)
		{
			reasons.add(uncheckedRegion);
		}

		for (BadWorldType type : BadWorldType.values())
		{
			if (type.isEnabled(config) && type.matches(worldTypes, activity))
			{
				reasons.add(type.getDisplayName());
			}
		}

		if (config.highPop() && playerCount(worldId, world) > config.highPopThreshold())
		{
			reasons.add("High Pop");
		}

		log.debug("World {} ({}): {}", worldId, activity, reasons);
		badWorldReason = reasons.isEmpty() ? null : String.join(", ", reasons);
		if (badWorldReason == null || !config.chatMessage())
		{
			lastChatWorld = 0;
		}
	}

	@Nullable
	private World findWorld(int worldId)
	{
		return worlds == null ? null : worlds.findWorld(worldId);
	}

	private int playerCount(int worldId, @Nullable World world)
	{
		Integer switcherPlayerCount = switcherPlayerCounts.get(worldId);
		if (switcherPlayerCount != null)
		{
			return switcherPlayerCount;
		}
		return world == null ? -1 : world.getPlayers();
	}

	private boolean isBadWorld(int worldId)
	{
		String world = Integer.toString(worldId);
		for (String badWorld : WORLD_SPLITTER.split(config.badWorlds()))
		{
			if (badWorld.equals(world))
			{
				return true;
			}
		}
		return false;
	}

	@Nullable
	private String uncheckedRegionName(World world)
	{
		WorldRegion region = world.getRegion();
		if (region == null)
		{
			return "Unknown";
		}

		switch (region)
		{
			case UNITED_STATES_OF_AMERICA:
				switch (client.getEnum(EnumID.WORLD_LOCATIONS).getIntValue(world.getId()))
				{
					case LOCATION_US_EAST:
						return config.usEast() ? null : "US East";
					case LOCATION_US_WEST:
						return config.usWest() ? null : "US West";
					default:
						return config.usEast() || config.usWest() ? null : "US";
				}
			case UNITED_KINGDOM:
				return config.unitedKingdom() ? null : "UK";
			case GERMANY:
				return config.germany() ? null : "German";
			case AUSTRALIA:
				return config.australia() ? null : "Australian";
			case BRAZIL:
				return config.brazil() ? null : "Brazilian";
			case JAPAN:
				return config.japan() ? null : "Japanese";
			case SINGAPORE:
				return config.singapore() ? null : "Singaporean";
			case SOUTH_AFRICA:
				return config.southAfrica() ? null : "South African";
			default:
				return Text.titleCase(region);
		}
	}

	@Provides
	BadWorldWarningConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BadWorldWarningConfig.class);
	}
}
