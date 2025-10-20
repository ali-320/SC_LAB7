package twitter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Filter {

    /**
     * Find tweets written by a particular user.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @param username Twitter username, case-insensitive.
     * @return all tweets in the list whose author is username.
     */
	public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
	    List<Tweet> result = new ArrayList<>();
	    for (Tweet t : tweets) {
	        // BUG: Using case-sensitive comparison instead of case-insensitive
	        if (t.getAuthor().equals(username)) {
	            result.add(t);
	        }
	    }
	    return result;
	}

    /**
     * Find tweets that were sent during a particular timespan.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @param timespan timespan
     * @return all tweets in the list that were sent during the timespan.
     */
    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        List<Tweet> result = new ArrayList<>();
        for (Tweet t : tweets) {
            if (!t.getTimestamp().isBefore(timespan.getStart()) &&
                !t.getTimestamp().isAfter(timespan.getEnd())) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Find tweets that contain certain words.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @param words list of words to search for, case-insensitive
     * @return all tweets in the list such that the tweet text includes at least one of the words.
     */
    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        // A Set prevents adding the same tweet multiple times
        Set<Tweet> resultSet = new HashSet<>();
        
        for (String word : words) {
            String lowerCaseWord = word.toLowerCase();
            for (Tweet t : tweets) {
                if (t.getText().toLowerCase().contains(lowerCaseWord)) {
                    resultSet.add(t);
                }
            }
        }
        // Convert the Set back to a List as required by the spec
        return new ArrayList<>(resultSet);
    }
}