import com.oocourse.spec3.exceptions.AcquaintanceNotFoundException;
import com.oocourse.spec3.exceptions.ArticleIdNotFoundException;
import com.oocourse.spec3.exceptions.ContributePermissionDeniedException;
import com.oocourse.spec3.exceptions.DeleteArticlePermissionDeniedException;
import com.oocourse.spec3.exceptions.DeleteOfficialAccountPermissionDeniedException;
import com.oocourse.spec3.exceptions.EmojiIdNotFoundException;
import com.oocourse.spec3.exceptions.EqualArticleIdException;
import com.oocourse.spec3.exceptions.EqualEmojiIdException;
import com.oocourse.spec3.exceptions.EqualMessageIdException;
import com.oocourse.spec3.exceptions.EqualOfficialAccountIdException;
import com.oocourse.spec3.exceptions.EqualPersonIdException;
import com.oocourse.spec3.exceptions.EqualRelationException;
import com.oocourse.spec3.exceptions.EqualTagIdException;
import com.oocourse.spec3.exceptions.MessageIdNotFoundException;
import com.oocourse.spec3.exceptions.OfficialAccountIdNotFoundException;
import com.oocourse.spec3.exceptions.PathNotFoundException;
import com.oocourse.spec3.exceptions.PersonIdNotFoundException;
import com.oocourse.spec3.exceptions.RelationNotFoundException;
import com.oocourse.spec3.exceptions.TagIdNotFoundException;
import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.NetworkInterface;
import com.oocourse.spec3.main.OfficialAccountInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class Network implements NetworkInterface {

    private HashMap<Integer, PersonInterface> persons;
    private HashSet<TagInterface> tags;
    private HashMap<Integer, OfficialAccountInterface> accounts;
    private HashSet<Integer> articles;
    private HashMap<Integer, Integer> articleContributors;
    private UnionFind unionFind;
    private int tripleSum;
    private HashMap<Integer, MessageInterface> messages;
    private ArrayList<Integer> emojiIdList;
    private HashMap<Integer, Integer> emojiHeatMap;
    private Strategy strategy;

    public Network() {
        this.persons = new HashMap<>();
        this.tags = new HashSet<>();
        this.unionFind = new UnionFind();
        this.tripleSum = 0;
        // hw10
        this.accounts = new HashMap<>();
        this.articles = new HashSet<>();
        this.articleContributors = new HashMap<>();
        this.messages = new HashMap<>();
        this.emojiIdList = new ArrayList<>();
        this.emojiHeatMap = new HashMap<>();
        this.strategy = new Strategy(this);
    }

    public PersonInterface[] getPersons() {
        PersonInterface[] result = new PersonInterface[persons.size()];
        int count = 0;
        for (PersonInterface person : persons.values()) {
            result[count++] = person;
        }
        return result;
    }

    public boolean containsPerson(int id) {
        return persons.containsKey(id);
    }

    public Person getPerson(int id) {
        if (containsPerson(id)) {
            return (Person) persons.get(id);
        } else {
            return null;
        }
    }

    public void addPerson(PersonInterface person) throws EqualPersonIdException {
        if (!containsPerson(person.getId())) {
            persons.put(person.getId(), person);
            unionFind.add(person.getId());
        } else {
            throw new EqualPersonIdException(person.getId());
        }
    }

    public void addRelation(int id1, int id2, int value)
            throws PersonIdNotFoundException, EqualRelationException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        } else if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        } else if (getPerson(id1).isLinked(getPerson(id2))) {
            throw new EqualRelationException(id1, id2);
        }
        modifyTagValue(id1, id2, value);
        getPerson(id1).addRelation(getPerson(id2), value);
        getPerson(id2).addRelation(getPerson(id1), value);
        unionFind.union(id1, id2);
        tripleSum += ((Person) persons.get(id1)).tripleNum(id2);
    }

    public void modifyRelation(int id1, int id2, int value)
            throws PersonIdNotFoundException, RelationNotFoundException, EqualPersonIdException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        } else if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        } else if (id1 == id2) {
            throw new EqualPersonIdException(id1);
        } else if (!getPerson(id1).isLinked(getPerson(id2))) {
            throw new RelationNotFoundException(id1, id2);
        }
        if (value + persons.get(id1).queryValue(persons.get(id2)) <= 0) {
            unionFind.disconnect(id1, id2);
            tripleSum -= ((Person) persons.get(id1)).tripleNum(id2);
            modifyTagValue(id1, id2, 0);
        } else {
            modifyTagValue(id1, id2, value + persons.get(id1).queryValue(persons.get(id2)));
        }
        getPerson(id1).modifyRelation(getPerson(id2), value);
        getPerson(id2).modifyRelation(getPerson(id1), value);
    }

    public int queryValue(int id1, int id2)
            throws PersonIdNotFoundException, RelationNotFoundException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        } else if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        } else if (!getPerson(id1).isLinked(getPerson(id2))) {
            throw new RelationNotFoundException(id1, id2);
        }
        return getPerson(id1).queryValue(getPerson(id2));
    }

    public boolean isCircle(int id1, int id2)
            throws PersonIdNotFoundException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        } else if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        }
        return unionFind.find(id1) == unionFind.find(id2);
    }

    public int queryTripleSum() {
        return tripleSum;
    }

    public void addTag(int personId, TagInterface tag)
            throws PersonIdNotFoundException, EqualTagIdException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (getPerson(personId).containsTag(tag.getId())) {
            throw new EqualTagIdException(tag.getId());
        }
        getPerson(personId).addTag(tag);
        tags.add(tag);
    }

    public void addPersonToTag(int personId1, int personId2, int tagId)
            throws PersonIdNotFoundException, TagIdNotFoundException,
            EqualPersonIdException, RelationNotFoundException {
        if (!containsPerson(personId1)) {
            throw new PersonIdNotFoundException(personId1);
        } else if (!containsPerson(personId2)) {
            throw new PersonIdNotFoundException(personId2);
        } else if (personId1 == personId2) {
            throw new EqualPersonIdException(personId1);
        } else if (!getPerson(personId2).isLinked(getPerson(personId1))) {
            throw new RelationNotFoundException(personId1, personId2);
        } else if (!getPerson(personId2).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        } else if (getPerson(personId2).getTag(tagId).hasPerson(getPerson(personId1))) {
            throw new EqualPersonIdException(personId1);
        }
        getPerson(personId2).getTag(tagId).addPerson(getPerson(personId1));
    }

    public int queryTagValueSum(int personId, int tagId)
            throws PersonIdNotFoundException, TagIdNotFoundException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!getPerson(personId).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        return getPerson(personId).getTag(tagId).getValueSum();
    }

    public void modifyTagValue(int id1, int id2, int value) {
        for (TagInterface tag : tags) {
            if (tag.hasPerson(persons.get(id1)) && tag.hasPerson(persons.get(id2))) {
                ((Tag) tag).modifyValueSum(id1, id2, value);
            }
        }
    }

    public int queryTagAgeVar(int personId, int tagId)
            throws PersonIdNotFoundException, TagIdNotFoundException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!getPerson(personId).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        return getPerson(personId).getTag(tagId).getAgeVar();
    }

    public void delPersonFromTag(int personId1, int personId2, int tagId)
            throws PersonIdNotFoundException, TagIdNotFoundException {
        if (!containsPerson(personId1)) {
            throw new PersonIdNotFoundException(personId1);
        } else if (!containsPerson(personId2)) {
            throw new PersonIdNotFoundException(personId2);
        } else if (!getPerson(personId2).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        } else if (!getPerson(personId2).getTag(tagId).hasPerson(getPerson(personId1))) {
            throw new PersonIdNotFoundException(personId1);
        }
        getPerson(personId2).getTag(tagId).delPerson(getPerson(personId1));
    }

    public void delTag(int personId, int tagId)
            throws PersonIdNotFoundException, TagIdNotFoundException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!getPerson(personId).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        getPerson(personId).delTag(tagId);
    }

    public int queryBestAcquaintance(int id) throws
            PersonIdNotFoundException, AcquaintanceNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        } else if (getPerson(id).idIsolated()) {
            throw new AcquaintanceNotFoundException(id);
        }
        return getPerson(id).getMaxValueId();
    }

    public int queryCoupleSum() {
        return strategy.getCoupleSum();
    }

    public int queryShortestPath(int id1, int id2) throws
            PersonIdNotFoundException, PathNotFoundException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        } else if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        } else if (!isCircle(id1, id2) && id1 != id2) {
            throw new PathNotFoundException(id1, id2);
        }
        return strategy.getShortestPath(id1, id2);
    }

    public boolean containsAccount(int id) {
        return accounts.containsKey(id);
    }

    public void createOfficialAccount(int personId, int accountId, String name)
            throws PersonIdNotFoundException, EqualOfficialAccountIdException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (containsAccount(accountId)) {
            throw new EqualOfficialAccountIdException(accountId);
        }
        OfficialAccount account = new OfficialAccount(personId, accountId, name);
        account.addFollower(persons.get(personId));
        accounts.put(accountId, account);
    }

    public void deleteOfficialAccount(int personId, int accountId)
            throws PersonIdNotFoundException, OfficialAccountIdNotFoundException,
            DeleteOfficialAccountPermissionDeniedException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        } else if (accounts.get(accountId).getOwnerId() != personId) {
            throw new DeleteOfficialAccountPermissionDeniedException(personId, accountId);
        }
        accounts.remove(accountId);
    }

    public boolean containsArticle(int id) {
        return articles.contains(id);
    }

    public void contributeArticle(int personId, int accountId, int articleId) throws
            PersonIdNotFoundException, OfficialAccountIdNotFoundException,
            EqualArticleIdException, ContributePermissionDeniedException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        } else if (containsArticle(articleId)) {
            throw new EqualArticleIdException(articleId);
        } else if (!accounts.get(accountId).containsFollower(getPerson(personId))) {
            throw new ContributePermissionDeniedException(personId, articleId);
        }
        articles.add(articleId);
        articleContributors.put(articleId, personId);
        accounts.get(accountId).addArticle(getPerson(personId), articleId);
        ((OfficialAccount) accounts.get(accountId)).
                followersAddReceivedArticle(articleId);
    }

    public void deleteArticle(int personId, int accountId, int articleId) throws
            PersonIdNotFoundException, OfficialAccountIdNotFoundException,
            ArticleIdNotFoundException, DeleteArticlePermissionDeniedException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        } else if (!accounts.get(accountId).containsArticle(articleId)) {
            throw new ArticleIdNotFoundException(articleId);
        } else if (accounts.get(accountId).getOwnerId() != personId) {
            throw new DeleteArticlePermissionDeniedException(personId, articleId);
        }
        articleContributors.remove(articleId);
        accounts.get(accountId).removeArticle(articleId);
        ((OfficialAccount) accounts.get(accountId)).
                followersRemoveReceivedArticle(articleId);
    }

    public void followOfficialAccount(int personId, int accountId) throws
            PersonIdNotFoundException, OfficialAccountIdNotFoundException, EqualPersonIdException  {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        } else if (accounts.get(accountId).containsFollower(getPerson(personId))) {
            throw new EqualPersonIdException(personId);
        }
        accounts.get(accountId).addFollower(persons.get(personId));
    }

    public int queryBestContributor(int id)
            throws OfficialAccountIdNotFoundException {
        if (!containsAccount(id)) {
            throw new OfficialAccountIdNotFoundException(id);
        } else {
            return accounts.get(id).getBestContributor();
        }
    }

    public List<Integer> queryReceivedArticles(int id)
            throws PersonIdNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        } else {
            return getPerson(id).queryReceivedArticles();
        }
    }

    public boolean containsMessage(int id) {
        return messages.containsKey(id);
    }

    public void addMessage(MessageInterface message) throws
            EqualMessageIdException, EmojiIdNotFoundException,
            EqualPersonIdException, ArticleIdNotFoundException {
        if (containsMessage(message.getId())) {
            throw new EqualMessageIdException(message.getId());
        } else if (message instanceof EmojiMessageInterface &&
                !containsEmojiId(((EmojiMessageInterface) message).getEmojiId())) {
            throw new EmojiIdNotFoundException(((EmojiMessageInterface) message).getEmojiId());
        } else if (message instanceof ForwardMessageInterface) {
            int articleId = ((ForwardMessageInterface) message).getArticleId();
            if (!containsArticle(articleId)) {
                throw new ArticleIdNotFoundException(articleId);
            } else if (!message.getPerson1().getReceivedArticles().contains(articleId)) {
                throw new ArticleIdNotFoundException(articleId);
            }
        }
        if (message.getType() == 0 && message.getPerson1().equals(message.getPerson2())) {
            throw new EqualPersonIdException(message.getPerson1().getId());
        }
        messages.put(message.getId(), message);
    }

    public MessageInterface getMessage(int id) {
        return messages.get(id);
    }

    public void sendMessage(int id) throws
            RelationNotFoundException, MessageIdNotFoundException, TagIdNotFoundException {
        if (!containsMessage(id)) {
            throw new MessageIdNotFoundException(id);
        }
        MessageInterface message = getMessage(id);
        Person person1 = (Person) message.getPerson1();
        Person person2 = (Person) message.getPerson2();
        Tag tag = (Tag) message.getTag();
        if (getMessage(id).getType() == 0 && !person1.isLinked(person2)) {
            throw new RelationNotFoundException(person1.getId(), person2.getId());
        }
        if (getMessage(id).getType() == 1 && !person1.containsTag(tag.getId())) {
            throw new TagIdNotFoundException(tag.getId());
        }
        strategy.sendMessage(message, person1, person2, tag);
        messages.remove(id);
    }

    public void emojiHeatRise(int emojiId) {
        emojiHeatMap.put(emojiId, emojiHeatMap.get(emojiId) + 1);
    }

    public int querySocialValue(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        } else {
            return getPerson(id).getSocialValue();
        }
    }

    public List<MessageInterface> queryReceivedMessages(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        }
        return getPerson(id).getReceivedMessages();
    }

    public boolean containsEmojiId(int id) {
        return emojiHeatMap.containsKey(id);
    }

    public void storeEmojiId(int id) throws EqualEmojiIdException {
        if (containsEmojiId(id)) {
            throw new EqualEmojiIdException(id);
        }
        emojiIdList.add(id);
        emojiHeatMap.put(id, 0);
    }

    public int queryMoney(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        }
        return getPerson(id).getMoney();
    }

    public int queryPopularity(int id) throws EmojiIdNotFoundException {
        if (!containsEmojiId(id)) {
            throw new EmojiIdNotFoundException(id);
        }
        return emojiHeatMap.get(id);
    }

    public int deleteColdEmoji(int limit) {
        Iterator<Integer> itId = emojiIdList.iterator();
        while (itId.hasNext()) {
            int id = itId.next();
            int heat = emojiHeatMap.get(id);
            if (heat < limit) {
                itId.remove();
                emojiHeatMap.remove(id);
            }
        }
        Iterator<HashMap.Entry<Integer, MessageInterface>> iterator =
                messages.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, MessageInterface> entry = iterator.next();
            if (entry.getValue() instanceof EmojiMessageInterface &&
                    !containsEmojiId(((EmojiMessageInterface) entry.getValue()).getEmojiId())) {
                iterator.remove();
            }
        }
        return emojiIdList.size();
    }

    public MessageInterface[] getMessages() {
        return messages.values().toArray(new MessageInterface[0]);
    }

    public int[] getEmojiIdList() {
        return emojiIdList.stream().mapToInt(i -> i).toArray();
    }

    public int[] getEmojiHeatList() {
        int[] list = new int[emojiIdList.size()];
        for (int i = 0; i < emojiIdList.size(); i++) {
            list[i] = emojiHeatMap.get(emojiIdList.get(i));
        }
        return list;
    }
}