package com.monsterhider;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.runelite.client.util.Text;

/**
 * Matches NPC names against the configured list. A matcher never changes, so the config
 * can be edited on one thread while another one draws. Answers are remembered per name,
 * because the same few names are asked for every frame.
 */
class NameMatcher
{
	static final NameMatcher NONE = new NameMatcher("", false);

	private final List<String> names;
	private final boolean wholeName;
	private final Map<String, Boolean> answers = new ConcurrentHashMap<>();

	NameMatcher(String csv, boolean wholeName)
	{
		this.names = Stream.of((csv == null ? "" : csv).split("[,\n]"))
			.map(NameMatcher::normalize)
			.filter(name -> !name.isEmpty())
			.distinct()
			.collect(Collectors.toList());
		this.wholeName = wholeName;
	}

	boolean isEmpty()
	{
		return names.isEmpty();
	}

	boolean matches(String npcName)
	{
		if (npcName == null || names.isEmpty())
		{
			return false;
		}
		return answers.computeIfAbsent(npcName, this::find);
	}

	private boolean find(String npcName)
	{
		String name = normalize(npcName);
		return names.stream().anyMatch(wholeName ? name::equals : name::contains);
	}

	private static String normalize(String name)
	{
		// Some names carry color tags or non-breaking spaces
		return Text.removeTags(name).replace('\u00A0', ' ').trim().toLowerCase(Locale.ROOT);
	}
}
