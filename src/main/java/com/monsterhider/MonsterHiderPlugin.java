package com.monsterhider;

import com.google.inject.Provides;
import java.awt.event.KeyEvent;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Renderable;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.callback.RenderCallback;
import net.runelite.client.callback.RenderCallbackManager;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Monster Hider",
	description = "Hide specific monsters by name using a keybind toggle",
	tags = {"npc", "hide", "monster", "entity"}
)
public class MonsterHiderPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private MonsterHiderConfig config;

	@Inject
	private KeyManager keyManager;

	@Inject
	private ClientThread clientThread;

	@Inject
	private RenderCallbackManager renderCallbackManager;

	private volatile boolean hideEnabled = false;
	private volatile NameMatcher npcsToHide = NameMatcher.NONE;

	private final RenderCallback renderCallback = new RenderCallback()
	{
		@Override
		public boolean addEntity(Renderable renderable, boolean ui)
		{
			return shouldDraw(renderable);
		}
	};

	private boolean hotkeyPressed = false;
	private final KeyListener keyListener = new KeyListener()
	{
		@Override
		public void keyTyped(KeyEvent e)
		{
		}

		@Override
		public void keyPressed(KeyEvent e)
		{
			if (!config.toggleKeybind().matches(e))
			{
				return;
			}

			// Don't fire while the user is focused on a text input widget. The normal chat
			// line is not one, so a plain letter as the hotkey also toggles while chatting.
			if (client.getFocusedInputFieldWidget() != null)
			{
				return;
			}

			if (hotkeyPressed)
			{
				return;
			}

			hotkeyPressed = true;
			toggleHiding();
			// Intentionally do NOT consume the event so the character still
			// reaches the game (e.g. lands in the chat input as normal).
		}

		@Override
		public void keyReleased(KeyEvent e)
		{
			if (config.toggleKeybind().matches(e))
			{
				hotkeyPressed = false;
			}
		}

		@Override
		public void focusLost()
		{
			hotkeyPressed = false;
		}
	};

	@Override
	protected void startUp() throws Exception
	{
		hideEnabled = false; // Default to showing all monsters on startup
		hotkeyPressed = false;
		updateNpcList();
		keyManager.registerKeyListener(keyListener);
		renderCallbackManager.register(renderCallback);
		log.debug("Monster Hider started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		renderCallbackManager.unregister(renderCallback);
		keyManager.unregisterKeyListener(keyListener);
		hideEnabled = false;
		hotkeyPressed = false;
		npcsToHide = NameMatcher.NONE;
		log.debug("Monster Hider stopped!");
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (MonsterHiderConfig.GROUP.equals(event.getGroup()))
		{
			updateNpcList();
		}
	}

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		updateNpcList();
	}

	private void toggleHiding()
	{
		boolean enabled = !hideEnabled;
		hideEnabled = enabled;

		String message = !enabled ? "Monster hiding disabled"
			: npcsToHide.isEmpty() ? "Monster hiding enabled, but your NPC Names list is empty"
			: "Monster hiding enabled";
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", message, null);
			}
		});
	}

	private void updateNpcList()
	{
		npcsToHide = new NameMatcher(config.npcNames(), config.matchWholeName());
	}

	// Render-callback hook: return false to skip drawing the renderable.
	// Using a RenderCallback instead of npc.setDead(true) ensures
	// hiding works reliably for bosses and for NPCs going through state changes
	// (freezing, phase transitions, shadow-realm swaps, etc.).
	private boolean shouldDraw(Renderable renderable)
	{
		return !hideEnabled
			|| !(renderable instanceof NPC)
			|| !npcsToHide.matches(((NPC) renderable).getName());
	}

	@Provides
	MonsterHiderConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(MonsterHiderConfig.class);
	}
}
