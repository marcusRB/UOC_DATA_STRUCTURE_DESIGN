package uoc.ds.pr.repository.linear;

import edu.uoc.ds.adt.nonlinear.HashTable;
import uoc.ds.pr.exceptions.UserProfileNotFoundException;
import uoc.ds.pr.model.UserProfile;

/** User profiles in a hash table keyed by identifier (PEC2 design). */
public class UserProfileRepository {

    public static final int MAX_USERS_ACCOUNTS = 10_000;

    private final HashTable<String, UserProfile> users = new HashTable<>(MAX_USERS_ACCOUNTS);

    public void addOrUpdateUserAccount(String userId, String name, String user, String pass) {
        UserProfile profile = users.get(userId);
        if (profile == null) {
            users.put(userId, new UserProfile(userId, name, user, pass));
        } else {
            profile.update(name, user, pass);
        }
    }

    public UserProfile getUserAccount(String userId) {
        return users.get(userId);
    }

    public UserProfile getUserOrThrow(String userId) throws UserProfileNotFoundException {
        UserProfile profile = users.get(userId);
        if (profile == null) throw new UserProfileNotFoundException();
        return profile;
    }

    public int numUserAccounts() {
        return users.size();
    }
}
