import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class Person implements PersonInterface {
    private int id;
    private String name;
    private int age;
    private HashMap<Integer, PersonInterface> acquaintance;
    private HashMap<Integer, Integer> value;
    private HashMap<Integer, TagInterface> tags;
    private int maxValueId;
    private int maxValue;
    // hw10
    private int receivedArticleNum;
    private HashMap<Integer, ArrayList<Node>> receivedArticles;
    private Node head;
    // hw11
    private int socialValue;
    private int money;
    private LinkedList<MessageInterface> messages;

    public Person(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.acquaintance = new HashMap<>();
        this.value = new HashMap<>();
        this.tags = new HashMap<>();
        this.maxValueId = -1;
        this.maxValue = -1;
        this.receivedArticleNum = 0;
        this.receivedArticles = new HashMap<>();
        this.head = null;
        this.socialValue = 0;
        this.money = 0;
        this.messages = new LinkedList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getMaxValueId() {
        return maxValueId;
    }

    public boolean containsTag(int id) {
        return tags.containsKey(id);
    }

    public List<Integer> getAcquaintanceId() {
        return new ArrayList<>(acquaintance.keySet());
    }

    public TagInterface getTag(int id) {
        if (tags.containsKey(id)) {
            return tags.get(id);
        } else {
            return null;
        }
    }

    public void addTag(TagInterface tag) {
        if (!tags.containsKey(tag.getId())) {
            tags.put(tag.getId(), tag);
        }
    }

    public void delTag(int id) {
        tags.remove(id);
    }

    public boolean equals(Object obj) {
        if (obj != null && obj instanceof PersonInterface) {
            return (((PersonInterface) obj).getId() == this.id);
        } else {
            return false;
        }
    }

    public boolean isLinked(PersonInterface person) {
        return acquaintance.containsKey(person.getId()) || person.getId() == this.id;
    }

    public int queryValue(PersonInterface person) {
        if (acquaintance.containsKey(person.getId())) {
            return value.get(person.getId());
        } else {
            return 0;
        }
    }

    private void updateMaxValue(PersonInterface person, int value) {
        if (value > this.maxValue ||
                (value == this.maxValue && person.getId() < this.maxValueId)) {
            this.maxValue = value;
            this.maxValueId = person.getId();
        } else if (person.getId() == this.maxValueId && value < this.maxValue) {
            this.maxValueId = -1;
            this.maxValue = -1;
            for (HashMap.Entry<Integer, Integer> entry : this.value.entrySet()) {
                if (entry.getValue() > this.maxValue ||
                        (entry.getValue() == this.maxValue && entry.getKey() < this.maxValueId)) {
                    this.maxValue = entry.getValue();
                    this.maxValueId = entry.getKey();
                }
            }
        }
    }

    private void removeAcquaintance(PersonInterface person) {
        this.acquaintance.remove(person.getId());
        this.value.remove(person.getId());
        for (HashMap.Entry<Integer, TagInterface> entry : this.tags.entrySet()) {
            Tag tag = (Tag) entry.getValue();
            tag.delPerson(person);
        }
        if (person.getId() == this.maxValueId) {
            this.maxValueId = -1;
            this.maxValue = -1;
            for (HashMap.Entry<Integer, Integer> entry : this.value.entrySet()) {
                if (entry.getValue() > this.maxValue ||
                        (entry.getValue() == this.maxValue && entry.getKey() < this.maxValueId)) {
                    this.maxValue = entry.getValue();
                    this.maxValueId = entry.getKey();
                }
            }
        }
    }

    public void addRelation(PersonInterface person, int value) {
        if (!acquaintance.containsKey(person.getId())) {
            this.acquaintance.put(person.getId(), person);
            this.value.put(person.getId(), value);
            updateMaxValue(person, value);
        }
    }

    public void modifyRelation(PersonInterface person, int value) {
        if (!acquaintance.containsKey(person.getId())) {
            this.addRelation(person, value);
        } else {
            if (value + this.value.get(person.getId()) > 0) {
                this.value.put(person.getId(), value + this.value.get(person.getId()));
                updateMaxValue(person, this.value.get(person.getId()));
            } else {
                removeAcquaintance(person);
            }
        }
    }

    public boolean idIsolated() {
        return acquaintance.isEmpty();
    }

    public int tripleNum(int id) {
        int count = 0;
        for (HashMap.Entry<Integer, PersonInterface> entry : acquaintance.entrySet()) {
            if (entry.getKey() != id &&
                    entry.getValue().isLinked(acquaintance.get(id))) {
                count++;
            }
        }
        return count;
    }

    public boolean strictEquals(PersonInterface person) {
        return this.id == person.getId();
    }

    // hw10
    public List<Integer> getReceivedArticles() {
        List<Integer> result = new ArrayList<>();
        Node p = head;
        while (p != null) {
            result.add(p.getValue());
            p = p.getNext();
        }
        return result;
    }

    public List<Integer> queryReceivedArticles() {
        List<Integer> result = new ArrayList<>();
        Node p = head;
        int limit = Math.min(receivedArticleNum, 5);
        for (int i = 0; i < limit; i++) {
            result.add(p.getValue());
            p = p.getNext();
        }
        return result;
    }

    public void addReceivedArticle(int articleId) {
        Node newNode = new Node(articleId);
        if (!receivedArticles.containsKey(articleId)) {
            receivedArticles.put(articleId, new ArrayList<>());
        }
        receivedArticles.get(articleId).add(newNode);
        if (head != null) {
            head.setPrev(newNode);
            newNode.setNext(head);
        }
        head = newNode;
        receivedArticleNum++;
    }

    public void removeReceivedArticle(int articleId) {
        ArrayList<Node> deleteNodeList = receivedArticles.get(articleId);
        if (deleteNodeList == null) {
            return;
        }
        for (Node deleteNode : deleteNodeList) {
            Node prev = deleteNode.getPrev();
            Node next = deleteNode.getNext();
            if (prev == null && next == null) {
                head = null;
            }
            else if (prev == null) {
                head = next;
                next.setPrev(null);
            } else if (next == null) {
                prev.setNext(null);
            } else {
                prev.setNext(next);
                next.setPrev(prev);
            }
        }
        receivedArticleNum -= deleteNodeList.size();
        receivedArticles.remove(articleId);
    }

    // hw11
    public void addSocialValue(int num) {
        this.socialValue += num;
    }

    public int getSocialValue() {
        return socialValue;
    }

    public List<MessageInterface> getMessages() {
        return messages;
    }

    public List<MessageInterface> getReceivedMessages() {
        List<MessageInterface> result = new ArrayList<>();
        int limit = Math.min(messages.size(), 5);
        for (int i = 0; i < limit; i++) {
            result.add(messages.get(i));
        }
        return result;
    }

    public void addMoney(int num) {
        this.money += num;
    }

    public int getMoney() {
        return money;
    }

    public void addMessage(MessageInterface message) {
        messages.addFirst(message);
    }
}