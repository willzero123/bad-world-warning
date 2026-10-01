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

import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import lombok.Getter;
import net.runelite.api.WorldType;

enum BadWorldType
{
	BLAST_FURNACE("Blast Furnace", BadWorldWarningConfig::blastFurnace, "blast furnace"),
	CASTLE_WARS("Castle Wars", BadWorldWarningConfig::castleWars, "castle wars"),
	FORESTRY("Forestry", BadWorldWarningConfig::forestry, "forestry"),
	GUARDIANS_OF_THE_RIFT("GotR", BadWorldWarningConfig::guardiansOfTheRift, "guardians of the rift", "gotr"),
	HIGH_RISK("High Risk", BadWorldWarningConfig::highRisk, WorldType.HIGH_RISK),
	HOUSE_PARTY("House Party", BadWorldWarningConfig::houseParty, "house party", "gilded altar"),
	PEST_CONTROL("Pest Control", BadWorldWarningConfig::pestControl, "pest control"),
	SALVAGING("Salvaging", BadWorldWarningConfig::salvaging, "salvaging"),
	TEMPOROSS("Tempoross", BadWorldWarningConfig::tempoross, "tempoross"),
	TRADE("Trade", BadWorldWarningConfig::trade, "trade"),
	WINTERTODT("Wintertodt", BadWorldWarningConfig::wintertodt, "wintertodt");

	@Getter
	private final String displayName;
	private final Predicate<BadWorldWarningConfig> enabled;
	@Nullable
	private final WorldType flag;
	@Nullable
	private final Pattern pattern;

	BadWorldType(String displayName, Predicate<BadWorldWarningConfig> enabled, WorldType flag)
	{
		this.displayName = displayName;
		this.enabled = enabled;
		this.flag = flag;
		this.pattern = null;
	}

	BadWorldType(String displayName, Predicate<BadWorldWarningConfig> enabled, String... words)
	{
		this.displayName = displayName;
		this.enabled = enabled;
		this.flag = null;
		this.pattern = Pattern.compile(
			Stream.of(words).map(Pattern::quote).collect(Collectors.joining("|", "\\b(?:", ")\\b")),
			Pattern.CASE_INSENSITIVE);
	}

	boolean isEnabled(BadWorldWarningConfig config)
	{
		return enabled.test(config);
	}

	boolean matches(Set<WorldType> worldTypes, String activity)
	{
		return flag != null ? worldTypes.contains(flag) : pattern.matcher(activity).find();
	}
}
