import com.oocourse.spec3.main.OfficialAccountInterface;
import com.oocourse.spec3.main.PersonInterface;

import java.util.HashMap;
import java.util.Map;

public class OfficialAccount implements OfficialAccountInterface {

    private int ownerId;
    private int id;
    private String name;
    private HashMap<Integer, PersonInterface> followers;
    private HashMap<Integer, Integer> articles;
    private HashMap<Integer, Integer> contributions;
    private HashMap<Integer, Integer> articleContributors;

    public OfficialAccount(int ownerId, int id, String name) {
        this.ownerId = ownerId;
        this.id = id;
        this.name = name;
        this.followers = new HashMap<>();
        this.articles = new HashMap<>();
        this.contributions = new HashMap<>();
        this.articleContributors = new HashMap<>();
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void addFollower(PersonInterface person) {
        if (!containsFollower(person)) {
            followers.put(person.getId(), person);
            contributions.put(person.getId(), 0);
        }
    }

    public boolean containsFollower(PersonInterface person) {
        return followers.containsKey(person.getId());
    }

    public void addArticle(PersonInterface person, int id) {
        if (!containsArticle(id)) {
            articles.put(id, person.getId());
            articleContributors.put(id, person.getId());
            int newContributions = contributions.get(person.getId()) + 1;
            contributions.put(person.getId(), newContributions);
        }
    }

    public boolean containsArticle(int id) {
        return articles.containsKey(id);
    }

    public void removeArticle(int id) {
        articles.remove(id);
        int personId = articleContributors.get(id);
        int newContributions = contributions.get(personId) - 1;
        contributions.put(personId, newContributions);
    }

    public int getBestContributor() {
        int maxContributions = -1;
        int bestContributor = -1;
        for (Map.Entry<Integer, Integer> entry : contributions.entrySet()) {
            if (entry.getValue() > maxContributions ||
                    (entry.getValue() == maxContributions && entry.getKey() < bestContributor)) {
                maxContributions = entry.getValue();
                bestContributor = entry.getKey();
            }
        }
        return bestContributor;
    }

    public void followersAddReceivedArticle(int articleId) {
        for (PersonInterface follower : followers.values()) {
            ((Person) follower).addReceivedArticle(articleId);
        }
    }

    public void followersRemoveReceivedArticle(int articleId) {
        for (PersonInterface follower : followers.values()) {
            ((Person) follower).removeReceivedArticle(articleId);
        }
    }
}
