/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    /*
     * Testing strategy for writtenBy():
     *   Partitions:
     *     - no tweets in list
     *     - one tweet in list
     *     - multiple tweets, some written by username
     *     - multiple tweets, none written by username
     *     - case-insensitive match
     *
     * Testing strategy for inTimespan():
     *   Partitions:
     *     - no tweets
     *     - all tweets inside timespan
     *     - some tweets inside, some outside
     *     - none inside
     *     - tweet exactly at start and end boundary
     *
     * Testing strategy for containing():
     *   Partitions:
     *     - no tweets
     *     - one tweet containing the word
     *     - multiple tweets containing the word
     *     - case-insensitive word
     *     - no matches
     *     - multiple words given, at least one matches
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "Alyssa", "Another tweet by Alyssa, talking!", d3);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    /* ---------- Tests for writtenBy() ---------- */

    @Test
    public void testWrittenByEmptyList() {
        List<Tweet> writtenBy = Filter.writtenBy(Collections.emptyList(), "alyssa");
        assertTrue("expected empty result", writtenBy.isEmpty());
    }

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "ALYSSA");
        assertEquals("expected 2 tweets by alyssa", 2, writtenBy.size());
        assertTrue(writtenBy.contains(tweet1));
        assertTrue(writtenBy.contains(tweet3));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "charlie");
        assertTrue("expected no tweets", writtenBy.isEmpty());
    }

    /* ---------- Tests for inTimespan() ---------- */

    @Test
    public void testInTimespanAllTweetsInside() {
        Instant start = Instant.parse("2016-02-17T09:00:00Z");
        Instant end = Instant.parse("2016-02-17T13:00:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertEquals("expected all tweets", 3, inTimespan.size());
    }

    @Test
    public void testInTimespanNoneInside() {
        Instant start = Instant.parse("2016-02-17T13:00:01Z");
        Instant end = Instant.parse("2016-02-17T14:00:00Z");
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertTrue("expected no tweets", inTimespan.isEmpty());
    }

    @Test
    public void testInTimespanBoundaryInclusive() {
        Instant start = d1;
        Instant end = d2;
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), new Timespan(start, end));
        assertTrue("expected tweet1 included", inTimespan.contains(tweet1));
        assertTrue("expected tweet2 included", inTimespan.contains(tweet2));
        assertFalse("expected tweet3 excluded", inTimespan.contains(tweet3));
    }

    /* ---------- Tests for containing() ---------- */

    @Test
    public void testContainingNoTweets() {
        List<Tweet> containing = Filter.containing(Collections.emptyList(), Arrays.asList("talk"));
        assertTrue("expected empty list", containing.isEmpty());
    }

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("reasonable"));
        assertEquals("expected 1 tweet", 1, containing.size());
        assertTrue(containing.contains(tweet1));
    }

    @Test
    public void testContainingMultipleTweetsMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        assertEquals("expected 2 tweets", 2, containing.size());
        assertTrue(containing.containsAll(Arrays.asList(tweet1, tweet2)));
    }

    @Test
    public void testContainingCaseInsensitiveWord() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("TALK"));
        assertEquals("expected 2 tweets", 2, containing.size());
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("python"));
        assertTrue("expected no tweets", containing.isEmpty());
    }

    @Test
    public void testContainingMultipleWordsOneMatches() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("java", "minutes"));
        assertEquals("expected tweet2 only", 1, containing.size());
        assertTrue(containing.contains(tweet2));
    }
}
