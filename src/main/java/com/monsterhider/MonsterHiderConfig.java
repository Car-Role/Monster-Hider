package com.monsterhider;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Keybind;

@ConfigGroup(MonsterHiderConfig.GROUP)
public interface MonsterHiderConfig extends Config
{
	String GROUP = "monsterhider";

	@ConfigItem(
		keyName = "toggleKeybind",
		name = "Toggle Keybind",
		description = "Keybind to toggle hiding monsters in the list. The hotkey does not consume the key press, so binds that produce a printable character (e.g. plain H) will also type into the chat input, and typing them in chat will toggle hiding. Use a function key or a combination with Ctrl.",
		position = 0
	)
	default Keybind toggleKeybind()
	{
		return new Keybind(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK);
	}

	@ConfigItem(
		keyName = "npcNames",
		name = "NPC Names",
		description = "Comma-separated list of NPC names to hide (e.g., 'Goblin, Cow, Guard')",
		position = 1
	)
	default String npcNames()
	{
		return "";
	}

	@ConfigItem(
		keyName = "matchWholeName",
		name = "Match Whole Name",
		description = "Only hide NPCs whose full name is in the list. When off, 'Rat' also hides 'Giant rat' and 'Pirate'",
		position = 2
	)
	default boolean matchWholeName()
	{
		return false;
	}
}
