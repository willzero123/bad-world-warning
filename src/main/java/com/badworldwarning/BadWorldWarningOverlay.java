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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentConstants;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

class BadWorldWarningOverlay extends OverlayPanel
{
	private static final String BAD_WORLD_TEXT = "BAD WORLD";

	private final BadWorldWarningPlugin plugin;
	private final BadWorldWarningConfig config;
	private Font warningFont;

	@Inject
	private BadWorldWarningOverlay(BadWorldWarningPlugin plugin, BadWorldWarningConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;

		setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		String reason = plugin.getBadWorldReason();
		if (reason == null || !config.warningOverlay())
		{
			return null;
		}

		graphics.setFont(warningFont);
		int width = graphics.getFontMetrics().stringWidth(BAD_WORLD_TEXT);
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(BAD_WORLD_TEXT)
			.color(config.warningColor())
			.build());

		if (config.showReasons())
		{
			Font reasonFont = FontManager.getRunescapeFont();
			FontMetrics reasonMetrics = graphics.getFontMetrics(reasonFont);
			width = Math.max(width, reasonMetrics.stringWidth(reason));
			panelComponent.getChildren().add(LineComponent.builder()
				.left(reason)
				.leftFont(reasonFont)
				.build());
		}

		panelComponent.setPreferredSize(new Dimension(width + ComponentConstants.STANDARD_BORDER * 2, 0));
		return super.render(graphics);
	}

	void updateConfig()
	{
		warningFont = FontManager.getRunescapeFont().deriveFont((float) config.fontSize());
	}
}
