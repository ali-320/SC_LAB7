/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    /*
     * Test case 1: 
     * Given: A user 'A' mentioning another single user 'B'.
     * Output: Maps A to B, showing that A follows B.
     */
    @Test
    public void testGuessFollowsSingleMention() {
    	Tweet t = new Tweet(1, "Ali", "Hello @Daud how are you?", Instant.now());
    	List <Tweet> tweets = Collections.singletonList(t);
    	
    	Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
    	
    	//Ali should appear as the follower
    	assertTrue(followsGraph.containsKey("ali"));
    	
    	//There should be only one value corresponding to Ali, showing that Ali follows Daud.
    	Set<String> follows = followsGraph.get("ali");
    	assertEquals(1, follows.size());
    	assertTrue(follows.contains("daud"));
    }
    
    /*
     * Test case 2: Multiple + Duplicate mentions
     * Given: Tweet in which author mentions multiple people.
     * Output: Duplicate mentions should only appear once, and all other mentions 
     * should be collected correctly.
     */
    @Test
    public void testGuessFollowsMultipleDuplicateMentions() {
    	Tweet t = new Tweet(2, "Alice", "Shoutout to @Bob @bob and @Charlie!", Instant.now());
        List<Tweet> tweets = Collections.singletonList(t);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        // Alice should follow Bob and Charlie
        assertTrue(graph.containsKey("alice"));
        Set<String> follows = graph.get("alice");
        assertEquals(2, follows.size());
        assertTrue(follows.contains("bob"));
        assertTrue(follows.contains("charlie"));
    	
    }
    
    /*
     * Test case 3: case Insensitivity
     * Given: Tweet in which author mentions another person, with capital and small letters.
     * Output: A mention like DAuD should appear as daud. 
     */
    @Test
    public void testGuessFollowsCaseInsensitivity() {
    	Tweet t1 = new Tweet(3, "ERNie", "Talking to @bErT now", Instant.now());
        Tweet t2 = new Tweet(4, "bert", "No mention here", Instant.now());
        List<Tweet> tweets = Arrays.asList(t1, t2);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        // Ernie's key normalized to lowercase
        assertTrue(graph.containsKey("ernie"));

        // Bert should appear in Ernie's follow list
        Set<String> follows = graph.get("ernie");
        assertTrue(follows.contains("bert"));

        // Bert didn’t mention anyone, so he shouldn’t be a key
        assertFalse(graph.containsKey("bert"));
    }
    
    /*
     * Test case 4: Self mentions
     * Given: Tweet in which author mentions him/herself.
     * Output: Such mention should not be mapped.
     */
    @Test
    public void testGuessFollowsSelfMention() {
    	Tweet t = new Tweet(5, "alice", "I love @Alice and coffee", Instant.now());
        List<Tweet> tweets = Collections.singletonList(t);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        // Self-mention is ignored => no follow relationship
        assertFalse(graph.containsKey("alice"));
        assertTrue(graph.isEmpty());
    }
    
    /**
     * Test Case 5:
     * Tweets with no @-mentions should not produce any follow relationships.
     */
    @Test
    public void testGuessFollowsNoMentions() {
        Tweet t1 = new Tweet(6, "john", "No mentions here", Instant.now());
        Tweet t2 = new Tweet(7, "mary", "Also nothing", Instant.now());
        List<Tweet> tweets = Arrays.asList(t1, t2);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        // Since no one mentioned anyone, graph must be empty
        assertNotNull(graph);
        assertTrue(graph.isEmpty());
    }
    
    /*
     * Test case 6: Empty list
     * Given: Empty list.
     * Output: The output graph should be empty.
     */
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    // INFLUENCER TEST CASES
    /*
     * Test case 1: Basic ranking with follower counts.
     * Given: A hashmap showing who follows whom.
     * Output: Name of each author and mentioned person with their follower count.
     */
    public void testInfluencersWithCount() {
        // Arrange: make sure each followed username is a separate set element
        Map<String, Set<String>> follows = new HashMap<>();
        follows.put("ali", new HashSet<>(Arrays.asList("hamza")));
        // FIXED: separate "hamza" and "ali" into two entries, not one comma-joined string
        follows.put("amna", new HashSet<>(Arrays.asList("hamza", "ali")));

        // Expected counts:
        // hamza is followed by ali and amna -> 2
        // ali is followed by amna -> 1
        // amna follows others but has 0 followers -> 0
        List<String> expected = Arrays.asList("hamza_2", "ali_1", "amna_0");

        // Act
        List<String> result = SocialNetwork.influencers(follows);

        // Assert
        assertEquals(expected, result);
    }
    
    /*
     * Test case 2: When a tie happens in follower count.
     * Given: A hashmap showing who follows whom, where there is a tie
     * Output: The tied usernames are displayed one by one.
     */
    @Test
    public void testInfluencersWithTie() {
    	Map<String, Set<String>> follows = new HashMap<>();
        follows.put("sara", new HashSet<>(Arrays.asList("ali")));
        follows.put("amna", new HashSet<>(Arrays.asList("hamza")));

        List<String> result = SocialNetwork.influencers(follows);

        assertTrue(result.indexOf("sara_0") > result.indexOf("ali_1"));
        assertTrue(result.indexOf("sara_0") > result.indexOf("hamza_1"));
    }
    
    /*
     * Test case 3: When an empty hashmap is passed.
     * Given: A empty hashmap
     * Output: An empty list.
     */
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */

}
