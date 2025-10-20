/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;
import java.time.Instant;
import java.util.*;
import org.junit.Test;

public class ExtractTest {

    /*
     * Testing strategy for getTimespan():
     * 
     * Partition the input as follows:
     *  - number of tweets: 1, >1
     *  - tweet order: chronological, reverse chronological
     *  - same timestamps or different timestamps
     *
     * For getMentionedUsers():
     * Partition the input tweets as follows:
     *  - tweets with no mentions
     *  - single mention
     *  - multiple mentions (in same or multiple tweets)
     *  - duplicates, case-insensitive handling
     *  - mention with punctuation after (e.g. "@user,")
     *  - text containing email addresses (should NOT count)
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa",
            "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle",
            "rivest talk in 30 minutes #hype", d2);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---- Tests for getTimespan() ----

    @Test
    public void testGetTimespanTwoTweetsChronological() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespanTwoTweetsReverseOrder() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
        assertEquals("expected start earliest", d1, timespan.getStart());
        assertEquals("expected end latest", d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespanSameTimestamp() {
        Tweet t1 = new Tweet(3, "user", "hi", d3);
        Tweet t2 = new Tweet(4, "user", "hello", d3);
        Timespan span = Extract.getTimespan(Arrays.asList(t1, t2));
        assertEquals("expected equal start", d3, span.getStart());
        assertEquals("expected equal end", d3, span.getEnd());
    }

    @Test
    public void testGetTimespanSingleTweet() {
        Timespan span = Extract.getTimespan(Arrays.asList(tweet1));
        assertEquals("start should be tweet time", d1, span.getStart());
        assertEquals("end should be tweet time", d1, span.getEnd());
    }

    // ---- Tests for getMentionedUsers() ----

    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue("expected empty set", mentioned.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMention() {
        Tweet t = new Tweet(3, "alice", "Hello @Bob,", d1);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue("expected one user", mentioned.contains("bob"));
        assertEquals("expected size 1", 1, mentioned.size());
    }

    @Test
    public void testGetMentionedUsersMultipleTweetsAndCase() {
        Tweet t1 = new Tweet(3, "a", "@BOB and @alice", d1);
        Tweet t2 = new Tweet(4, "b", "chat with @bob later", d2);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(t1, t2));
        assertTrue(mentioned.contains("bob"));
        assertTrue(mentioned.contains("alice"));
        assertEquals("duplicates removed", 2, mentioned.size());
    }

    @Test
    public void testGetMentionedUsersIgnoreEmailAddress() {
        Tweet t = new Tweet(3, "c", "Contact me at bob@mit.edu", d2);
        Set<String> mentioned = Extract.getMentionedUsers(Arrays.asList(t));
        assertTrue("email address should not count as mention", mentioned.isEmpty());
    }
}