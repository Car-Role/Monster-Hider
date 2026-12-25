package com.monsterhider;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class NameMatcherTest
{
	@Test
	public void matchesPartOfNameByDefault()
	{
		NameMatcher matcher = new NameMatcher(" Goblin ,, RAT", false);
		assertTrue(matcher.matches("goblin"));
		assertTrue(matcher.matches("Giant rat"));
		assertTrue(matcher.matches("Pirate"));
		assertFalse(matcher.matches("Cow"));
	}

	@Test
	public void wholeNameOnly()
	{
		NameMatcher matcher = new NameMatcher("Rat, Black Guard", true);
		assertTrue(matcher.matches("Rat"));
		assertTrue(matcher.matches("Black\u00A0guard"));
		assertFalse(matcher.matches("Pirate"));
		assertFalse(matcher.matches("Guard"));
	}

	@Test
	public void ignoresColorTags()
	{
		assertTrue(new NameMatcher("Goblin", true).matches("<col=00ffff>Goblin</col>"));
	}

	@Test
	public void emptyListHidesNothing()
	{
		for (String csv : new String[]{null, "", " , ,"})
		{
			NameMatcher matcher = new NameMatcher(csv, false);
			assertTrue(matcher.isEmpty());
			assertFalse(matcher.matches("Goblin"));
			assertFalse(matcher.matches(null));
		}
	}
}
