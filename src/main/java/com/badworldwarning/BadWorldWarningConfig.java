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

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(BadWorldWarningConfig.GROUP)
public interface BadWorldWarningConfig extends Config
{
	String GROUP = "bad-world-warning";

	@ConfigSection(
		name = "Acceptable Regions",
		description = "Warn when you're on a world outside the checked regions",
		position = 0
	)
	String REGIONS_SECTION = "regionsSection";

	@ConfigSection(
		name = "Bad World Types",
		description = "Warn when you're on any of the checked world types",
		position = 1
	)
	String BAD_WORLD_TYPES_SECTION = "badWorldTypesSection";

	@ConfigSection(
		name = "Bad World List",
		description = "Warn when you're on any of these worlds",
		position = 2
	)
	String BAD_WORLD_LIST_SECTION = "badWorldListSection";

	@ConfigSection(
		name = "High Population",
		description = "Warn when your world has a lot of players on it",
		position = 3
	)
	String HIGH_POP_SECTION = "highPopSection";

	@ConfigSection(
		name = "Warning",
		description = "How to warn you about bad worlds",
		position = 4
	)
	String WARNING_SECTION = "warningSection";

	@ConfigItem(
		keyName = "usEast",
		name = "US East",
		description = "US East worlds",
		section = REGIONS_SECTION,
		position = 0
	)
	default boolean usEast()
	{
		return true;
	}

	@ConfigItem(
		keyName = "usWest",
		name = "US West",
		description = "US West worlds",
		section = REGIONS_SECTION,
		position = 1
	)
	default boolean usWest()
	{
		return true;
	}

	@ConfigItem(
		keyName = "unitedKingdom",
		name = "UK",
		description = "UK worlds",
		section = REGIONS_SECTION,
		position = 2
	)
	default boolean unitedKingdom()
	{
		return true;
	}

	@ConfigItem(
		keyName = "germany",
		name = "Germany",
		description = "German worlds",
		section = REGIONS_SECTION,
		position = 3
	)
	default boolean germany()
	{
		return true;
	}

	@ConfigItem(
		keyName = "australia",
		name = "Australia",
		description = "Australian worlds",
		section = REGIONS_SECTION,
		position = 4
	)
	default boolean australia()
	{
		return true;
	}

	@ConfigItem(
		keyName = "brazil",
		name = "Brazil",
		description = "Brazilian worlds",
		section = REGIONS_SECTION,
		position = 5
	)
	default boolean brazil()
	{
		return true;
	}

	@ConfigItem(
		keyName = "japan",
		name = "Japan",
		description = "Japanese worlds",
		section = REGIONS_SECTION,
		position = 6
	)
	default boolean japan()
	{
		return true;
	}

	@ConfigItem(
		keyName = "singapore",
		name = "Singapore",
		description = "Singaporean worlds",
		section = REGIONS_SECTION,
		position = 7
	)
	default boolean singapore()
	{
		return true;
	}

	@ConfigItem(
		keyName = "southAfrica",
		name = "South Africa",
		description = "South African worlds",
		section = REGIONS_SECTION,
		position = 8
	)
	default boolean southAfrica()
	{
		return true;
	}

	@ConfigItem(
		keyName = "blastFurnace",
		name = "Blast Furnace",
		description = "Warn on Blast Furnace worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 0
	)
	default boolean blastFurnace()
	{
		return false;
	}

	@ConfigItem(
		keyName = "castleWars",
		name = "Castle Wars",
		description = "Warn on Castle Wars worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 1
	)
	default boolean castleWars()
	{
		return false;
	}

	@ConfigItem(
		keyName = "forestry",
		name = "Forestry",
		description = "Warn on Forestry worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 2
	)
	default boolean forestry()
	{
		return false;
	}

	@ConfigItem(
		keyName = "guardiansOfTheRift",
		name = "Guardians of the Rift",
		description = "Warn on Guardians of the Rift worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 3
	)
	default boolean guardiansOfTheRift()
	{
		return false;
	}

	@ConfigItem(
		keyName = "highRisk",
		name = "High Risk",
		description = "Warn on High Risk worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 4
	)
	default boolean highRisk()
	{
		return false;
	}

	@ConfigItem(
		keyName = "houseParty",
		name = "House Party",
		description = "Warn on House Party worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 5
	)
	default boolean houseParty()
	{
		return false;
	}

	@ConfigItem(
		keyName = "pestControl",
		name = "Pest Control",
		description = "Warn on Pest Control worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 6
	)
	default boolean pestControl()
	{
		return false;
	}

	@ConfigItem(
		keyName = "salvaging",
		name = "Salvaging",
		description = "Warn on Salvaging worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 7
	)
	default boolean salvaging()
	{
		return false;
	}

	@ConfigItem(
		keyName = "tempoross",
		name = "Tempoross",
		description = "Warn on Tempoross worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 8
	)
	default boolean tempoross()
	{
		return false;
	}

	@ConfigItem(
		keyName = "trade",
		name = "Trade",
		description = "Warn on Trade worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 9
	)
	default boolean trade()
	{
		return false;
	}

	@ConfigItem(
		keyName = "wintertodt",
		name = "Wintertodt",
		description = "Warn on Wintertodt worlds",
		section = BAD_WORLD_TYPES_SECTION,
		position = 10
	)
	default boolean wintertodt()
	{
		return false;
	}

	@ConfigItem(
		keyName = "badWorlds",
		name = "World numbers",
		description = "World numbers to warn on, separated by commas",
		section = BAD_WORLD_LIST_SECTION,
		position = 0
	)
	default String badWorlds()
	{
		return "";
	}

	@ConfigItem(
		keyName = "highPop",
		name = "Warn on high pop",
		description = "Warn on high population worlds",
		section = HIGH_POP_SECTION,
		position = 0
	)
	default boolean highPop()
	{
		return false;
	}

	@Range(
		min = 1,
		max = 2000
	)
	@ConfigItem(
		keyName = "highPopThreshold",
		name = "Population over",
		description = "Warn when your world has more players than this",
		section = HIGH_POP_SECTION,
		position = 1
	)
	default int highPopThreshold()
	{
		return 1000;
	}

	@ConfigItem(
		keyName = "warningOverlay",
		name = "Warning overlay",
		description = "Show the warning overlay while you're on a bad world",
		section = WARNING_SECTION,
		position = 0
	)
	default boolean warningOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chatMessage",
		name = "Chat message",
		description = "Show a warning in your chatbox when you're on a bad world",
		section = WARNING_SECTION,
		position = 1
	)
	default boolean chatMessage()
	{
		return false;
	}

	@Range(
		min = 0
	)
	@Units(Units.MINUTES)
	@ConfigItem(
		keyName = "chatRepeatMinutes",
		name = "Repeat chat every",
		description = "Minutes between chat warnings on the same bad world. Set to 0 to warn only once.",
		section = WARNING_SECTION,
		position = 2
	)
	default int chatRepeatMinutes()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "warningColor",
		name = "Warning color",
		description = "Color of the overlay text",
		section = WARNING_SECTION,
		position = 3
	)
	default Color warningColor()
	{
		return Color.RED;
	}

	@Range(
		min = 8,
		max = 64
	)
	@ConfigItem(
		keyName = "fontSize",
		name = "Font size",
		description = "Size of the overlay text",
		section = WARNING_SECTION,
		position = 4
	)
	default int fontSize()
	{
		return 20;
	}

	@ConfigItem(
		keyName = "showReasons",
		name = "Show reasons",
		description = "Show why the world is bad in the overlay and chat message",
		section = WARNING_SECTION,
		position = 5
	)
	default boolean showReasons()
	{
		return true;
	}
}
