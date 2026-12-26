package uoc.ds.pr.repository.linear;

import uoc.ds.pr.exceptions.UserProfileNotFoundException;
import uoc.ds.pr.model.UserProfile;
import uoc.ds.pr.util.DSListArray;


public class UserProfileRepository extends AbstractRepository<UserProfile> {

    public static final int MAX_USERS_ACCOUNTS = 10_000;

    public UserProfileRepository() {
        super(new DSListArray<>(MAX_USERS_ACCOUNTS));
    }

    public UserProfile addOrUpdateUserAccount(String userId, String name, String user, String pass) {
        return addElement(userId,
                key -> new UserProfile(key, name, user, pass),
                (userAccount, data) -> ((UserProfile) userAccount).update(name, user, pass)
        );
    }

    public UserProfile getUserAccount(String userId) {
        return getElement(userId);
    }

    public UserProfile getUserOrThrow(String userId) throws UserProfileNotFoundException {
        return getElementOrThrow(userId, UserProfileNotFoundException::new);
    }

    public int numUserAccounts() {
        return numElements();
    }
}
