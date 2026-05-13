import com.oocourse.spec3.exceptions.AcquaintanceNotFoundException;
import com.oocourse.spec3.exceptions.ArticleIdNotFoundException;
import com.oocourse.spec3.exceptions.EmojiIdNotFoundException;
import com.oocourse.spec3.exceptions.EqualEmojiIdException;
import com.oocourse.spec3.exceptions.EqualMessageIdException;
import com.oocourse.spec3.exceptions.EqualPersonIdException;
import com.oocourse.spec3.exceptions.EqualRelationException;
import com.oocourse.spec3.exceptions.EqualTagIdException;
import com.oocourse.spec3.exceptions.MessageIdNotFoundException;
import com.oocourse.spec3.exceptions.PersonIdNotFoundException;
import com.oocourse.spec3.exceptions.RelationNotFoundException;
import com.oocourse.spec3.exceptions.TagIdNotFoundException;
import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.RedEnvelopeMessageInterface;
import com.oocourse.spec3.main.TagInterface;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.util.*;

import static org.junit.Assert.*;
@RunWith(Parameterized.class)
public class NetworkTest {

    private Network originalNetwork;
    private Network processedNetwork;
    private static ArrayList<Integer> idList;
    private static HashMap<Integer, PersonInterface> personMap;
    private static HashMap<Integer, PersonInterface> clonePersonMap;
    private static ArrayList<Integer> messageIdList;
    private static ArrayList<Integer> emojiIdList;
    private static ArrayList<Integer> tagIdList;
    private static HashMap<Integer, TagInterface> tagMap;
    private static ArrayList<MessageInterface> messageList;
    private static HashMap<Integer, ArrayList<TagInterface>> personTagMap;
    private static ArrayList<Integer> emojiHeatList;
    private static HashMap<Integer, ArrayList<Integer>> personLinkMap;

    public NetworkTest(Network originalNetwork, Network processedNetwork) {
        this.originalNetwork = originalNetwork;
        this.processedNetwork = processedNetwork;
    }

    @Parameters
    public static Collection data() throws
            EqualPersonIdException, PersonIdNotFoundException,
            EqualRelationException, RelationNotFoundException {
        Random random = new Random();
        int testNum = 20;
        Object[][] object = new Object[testNum][];
        for (int i = 0; i < testNum; i++) {
            Network originalNetwork = new Network();
            Network processedNetwork = new Network();
            idList = new ArrayList<>();
            personMap = new HashMap<>();
            clonePersonMap = new HashMap<>();
            emojiIdList = new ArrayList<>();
            tagIdList = new ArrayList<>();
            tagMap = new HashMap<>();
            messageList = new ArrayList<>();
            messageIdList = new ArrayList<>();
            personTagMap = new HashMap<>();
            personLinkMap = new HashMap<>();
            for (int j = 0; j < 10; j++) {
                ap(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 60; j++) {
                ar(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 10; j++) {
                at(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 30; j++) {
                att(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 10; j++) {
                sei(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 100; j++) {
                am(originalNetwork, processedNetwork);
            }
            for (int j = 0; j < 50; j++) {
                sm(originalNetwork, processedNetwork);
            }
            object[i] = new Object[]{originalNetwork, processedNetwork};
        }
        return Arrays.asList(object);
    }

    public static void ap(Network originalNetwork, Network processedNetwork) throws EqualPersonIdException {
        PersonInterface person = generatePerson();
        PersonInterface clonePerson = deepClonePerson(person);
        personMap.put(person.getId(), person);
        clonePersonMap.put(clonePerson.getId(), clonePerson);
        originalNetwork.addPerson(person);
        processedNetwork.addPerson(clonePerson);
        idList.add(person.getId());
    }

    public static void ar(Network originalNetwork, Network processedNetwork) {
        int id1 = getRandomId();
        int id2 = getRandomId();
        while (id1 == id2) {
            id2 = getRandomId();
        }
        Random random = new Random();
        int value = random.nextInt(100);
        if (!personLinkMap.containsKey(id1)) {
            personLinkMap.put(id1, new ArrayList<>());
        }
        if (!personLinkMap.containsKey(id2)) {
            personLinkMap.put(id2, new ArrayList<>());
        }
        personLinkMap.get(id1).add(id2);
        personLinkMap.get(id2).add(id1);
        System.out.println("ar " + id1 + " " + id2 + " " + value);
        try {
            originalNetwork.addRelation(id1, id2, value);
            processedNetwork.addRelation(id1, id2, value);
        } catch (EqualRelationException e) {
            return;
        } catch (PersonIdNotFoundException e) {
            return;
        }
    }

    public static void am(Network originalNetwork, Network processedNetwork) {
        MessageInterface message = generateMessage();
        MessageInterface cloneMessage = deepCloneMessage(message);
        messageList.add(message);
        messageIdList.add(message.getId());
        try {
            originalNetwork.addMessage(message);
            processedNetwork.addMessage(cloneMessage);
        } catch (EqualMessageIdException e) {
            return;
        } catch (EmojiIdNotFoundException e) {
            return;
        } catch (EqualPersonIdException e) {
            return;
        } catch (ArticleIdNotFoundException e) {
            return;
        }
    }

    public static void sm(Network originalNetwork, Network processedNetwork) {
        Random random = new Random();
        int index = random.nextInt(messageList.size());
        MessageInterface message = messageList.get(index);
        messageList.remove(index);
        try {
            originalNetwork.sendMessage(message.getId());
            processedNetwork.sendMessage(message.getId());
        } catch (RelationNotFoundException | MessageIdNotFoundException | TagIdNotFoundException e) {
            return;
        }
        System.out.println("sm " + message.getId());
    }

    public static void at(Network originalNetwork, Network processedNetwork) {
        int personId = getRandomId();
        TagInterface tag = generateTag();
        while (personMap.get(personId).containsTag(tag.getId())) {
            tag = generateTag();
        }
        tagIdList.add(tag.getId());
        tagMap.put(tag.getId(), tag);
        try {
            originalNetwork.addTag(personId, tag);
            processedNetwork.addTag(personId, deepCloneTag(tag));
        } catch (PersonIdNotFoundException | EqualTagIdException e) {
            return;
        }
        if (!personTagMap.containsKey(personId)) {
            personTagMap.put(personId, new ArrayList<>());
        }
        personTagMap.get(personId).add(tag);
        System.out.println("at " + personId + " " + tag.getId());
    }

    public static void att(Network originalNetwork, Network processedNetwork) {
        int personId2 = getRandomId();
        while (!personTagMap.containsKey(personId2)) {
            personId2 = getRandomId();
        }
        Random random = new Random();
        int index = random.nextInt(personTagMap.get(personId2).size());
        TagInterface tag = personTagMap.get(personId2).get(index);
        int personId = getRandomId();
        while (!personMap.get(personId2).isLinked(personMap.get(personId)) || personId == personId2) {
            personId = getRandomId();
        }
        try {
            originalNetwork.addPersonToTag(personId, personId2, tag.getId());
            processedNetwork.addPersonToTag(personId, personId2, tag.getId());
        } catch (PersonIdNotFoundException e) {
            return;
        } catch (TagIdNotFoundException e) {
            return;
        } catch (EqualPersonIdException e) {
            return;
        } catch (RelationNotFoundException e) {
            return;
        }
        System.out.println("att " + personId + " " + personId2 + " " + tag.getId());
    }

    public static void sei(Network originalNetwork, Network processedNetwork) {
        int emojiId = generateEmojiId();
        emojiIdList.add(emojiId);
        try {
            originalNetwork.storeEmojiId(emojiId);
            processedNetwork.storeEmojiId(emojiId);
        } catch (EqualEmojiIdException e) {
            return;
        }
        System.out.println("sei " + emojiId);
    }

    public static PersonInterface generatePerson() {
        int id = generateId();
        while (idList.contains(id)) {
            id = getRandomId();
        }
        String name = generateName();
        int age = generateAge();
        System.out.println("ap " + id + " " + name + " " + age);
        return new Person(id, name, age);
    }

    public static PersonInterface deepClonePerson(PersonInterface person) {
        return new Person(person.getId(), person.getName(), person.getAge());
    }

    public static TagInterface generateTag() {
        int tagId = generateTagId();
        return new Tag(tagId);
    }

    public static TagInterface deepCloneTag(TagInterface tag) {
        return new Tag(tag.getId());
    }

    public static MessageInterface deepCloneMessage(MessageInterface message) {
        int type = message.getType();
        int id = message.getId();
        PersonInterface person1 = message.getPerson1();
        PersonInterface person2 = message.getPerson2();
        TagInterface tag = message.getTag();
        if (message instanceof EmojiMessageInterface) {
            EmojiMessageInterface emojiMessage = (EmojiMessageInterface) message;
            if (type == 0) {
                return new EmojiMessage(emojiMessage.getId(), emojiMessage.getEmojiId(),
                        clonePersonMap.get(person1.getId()), clonePersonMap.get(person2.getId()));
            } else {
                return new EmojiMessage(emojiMessage.getId(), emojiMessage.getEmojiId(),
                        clonePersonMap.get(person1.getId()), tagMap.get(tag.getId()));
            }
        } else if (message instanceof ForwardMessageInterface) {
            ForwardMessageInterface forwardMessage = (ForwardMessageInterface) message;
            if (type == 0) {
                return new ForwardMessage(forwardMessage.getId(), forwardMessage.getArticleId(),
                        clonePersonMap.get(person1.getId()), clonePersonMap.get(person2.getId()));
            } else {
                return new ForwardMessage(forwardMessage.getId(), forwardMessage.getArticleId(),
                        clonePersonMap.get(person1.getId()), tagMap.get(tag.getId()));
            }
        } else if (message instanceof RedEnvelopeMessageInterface) {
            RedEnvelopeMessageInterface redEnvelopeMessage = (RedEnvelopeMessageInterface) message;
            if (type == 0) {
                return new RedEnvelopeMessage(redEnvelopeMessage.getId(), redEnvelopeMessage.getMoney(),
                        clonePersonMap.get(person1.getId()), clonePersonMap.get(person2.getId()));
            } else {
                return new RedEnvelopeMessage(redEnvelopeMessage.getId(), redEnvelopeMessage.getMoney(),
                        clonePersonMap.get(person1.getId()), tagMap.get(tag.getId()));
            }
        } else {
            if (type == 0) {
                return new Message(message.getId(), message.getSocialValue(),
                        clonePersonMap.get(person1.getId()), clonePersonMap.get(person2.getId()));
            } else {
                return new Message(message.getId(), message.getSocialValue(),
                        clonePersonMap.get(person1.getId()), tagMap.get(tag.getId()));
            }
        }
    }

    public static int generateId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int id = random.nextInt(Integer.MAX_VALUE);
        while (idList.contains(id)) {
            id = random.nextInt(Integer.MAX_VALUE);
        }
        return id;
    }

    public static int generateTagId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        return random.nextInt(Integer.MAX_VALUE);
    }

    public static String generateName() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        int length = random.nextInt(20) + 1;

        for (int i = 0; i < length; i++) {
            // 随机选择一个字符
            int index = random.nextInt(letters.length());
            char randomChar = letters.charAt(index);
            sb.append(randomChar);
        }

        return sb.toString();
    }

    public static int generateAge() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int age = random.nextInt(100);
        return age;
    }

    public static int getRandomId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int id = random.nextInt(idList.size());
        return idList.get(id);
    }

    public static int getRandomTagId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int id = random.nextInt(tagIdList.size());
        return tagIdList.get(id);
    }

    public static int generateEmojiId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int id = random.nextInt(Integer.MAX_VALUE);
        while (emojiIdList.contains(id)) {
            id = random.nextInt(Integer.MAX_VALUE);
        }
        return id;
    }

    public static MessageInterface generateMessage() {
        Random random = new Random();
        int probability = random.nextInt(10);
        if (probability < 5) {
            return generateEmojiMessage();
        } else if (probability < 8) {
            return generateForwardMessage();
        } else {
            return generateRedEnvelopeMessage();
        }
    }

    public static EmojiMessageInterface generateEmojiMessage() {
        Random random = new Random();
        int type = random.nextInt(2);
        if (type == 0) {
            int messageId = generateMessageId();
            int emojiNumber = emojiIdList.get(random.nextInt(emojiIdList.size()));
            int id1 = getRandomId();
            while (!personLinkMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int id2 = personLinkMap.get(id1).get(random.nextInt(personLinkMap.get(id1).size()));
            System.out.println("aem " + messageId + " " + emojiNumber + " " + type + " " +  id1 + " " + id2);
            return new EmojiMessage(messageId, emojiNumber, personMap.get(id1), personMap.get(id2));
        } else {
            int messageId = generateMessageId();
            int emojiNumber = random.nextInt(100);
            int id1 = getRandomId();
            while (!personTagMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int tagId = getRandomTagId();
            while (!personMap.get(id1).containsTag(tagId)) {
                tagId = getRandomTagId();
            }
            System.out.println("aem " + messageId + " " + emojiNumber + " " + type + " " +  id1 + " " + tagId);
            return new EmojiMessage(messageId, emojiNumber, personMap.get(id1), tagMap.get(tagId));
        }
    }

    public static ForwardMessageInterface generateForwardMessage() {
        Random random = new Random();
        int type = random.nextInt(2);
        if (type == 0) {
            int messageId = generateMessageId();
            int articleId = random.nextInt(100);
            int id1 = getRandomId();
            while (!personLinkMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int id2 = personLinkMap.get(id1).get(random.nextInt(personLinkMap.get(id1).size()));
            System.out.println("afm " + messageId + " " + articleId + " " + type + " " +  id1 + " " + id2);
            return new ForwardMessage(messageId, articleId, personMap.get(id1), personMap.get(id2));
        } else {
            int messageId = generateMessageId();
            int articleId = random.nextInt(100);
            int id1 = getRandomId();
            while (!personTagMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int tagId = getRandomTagId();
            while (!personMap.get(id1).containsTag(tagId)) {
                tagId = getRandomTagId();
            }
            System.out.println("afm " + messageId + " " + articleId + " " + type + " " +  id1 + " " + tagId);
            return new ForwardMessage(messageId, articleId, personMap.get(id1), tagMap.get(tagId));
        }
    }

    public static RedEnvelopeMessageInterface generateRedEnvelopeMessage() {
        Random random = new Random();
        int type = random.nextInt(2);
        if (type == 0) {
            int messageId = generateMessageId();
            int money = random.nextInt(500);
            int id1 = getRandomId();
            while (!personLinkMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int id2 = personLinkMap.get(id1).get(random.nextInt(personLinkMap.get(id1).size()));
            System.out.println("arem " + messageId + " " + money + " " + type + " " +  id1 + " " + id2);
            return new RedEnvelopeMessage(messageId, money, personMap.get(id1), personMap.get(id2));
        } else {
            int messageId = generateMessageId();
            int money = random.nextInt(500);
            int id1 = getRandomId();
            while (!personTagMap.containsKey(id1)) {
                id1 = getRandomId();
            }
            int tagId = getRandomTagId();
            while (!personMap.get(id1).containsTag(tagId)) {
                tagId = getRandomTagId();
            }
            System.out.println("arem " + messageId + " " + money + " " + type + " " +  id1 + " " + tagId);
            return new RedEnvelopeMessage(messageId, money, personMap.get(id1), tagMap.get(tagId));
        }
    }

    public static int generateMessageId() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int id = random.nextInt(Integer.MAX_VALUE);
        while (messageIdList.contains(id)) {
            id = random.nextInt(Integer.MAX_VALUE);
        }
        return id;
    }

    @Test
    public void deleteColdEmoji() {
        long seed = System.currentTimeMillis();
        Random random = new Random(seed);
        int limit = random.nextInt(20);
        System.out.println("dce " + limit);
        MessageInterface[] originalMessages = originalNetwork.getMessages();
        int[] originalEmojiIdList = originalNetwork.getEmojiIdList();
        int[] originalEmojiHeatList = originalNetwork.getEmojiHeatList();
        int [] deleteEmojiIdList = new int[originalEmojiIdList.length];
        int [] remainEmojiIdList = new int[originalEmojiIdList.length];
        int [] remainEmojiHeatList = new int[originalEmojiIdList.length];
        int [] deleteEmojiHeatList = new int[originalEmojiIdList.length];
        int deleteCount = 0;
        int remainCount = 0;
        for (int i = 0; i < originalEmojiIdList.length; i++) {
            if (originalEmojiHeatList[i] < limit) {
                deleteEmojiIdList[deleteCount] = originalEmojiIdList[i];
                deleteEmojiHeatList[deleteCount] = originalEmojiHeatList[i];
                deleteCount++;
            } else {
                remainEmojiIdList[remainCount] = originalEmojiIdList[i];
                remainEmojiHeatList[remainCount] = originalEmojiHeatList[i];
                remainCount++;
            }
        }
        HashMap<Integer, MessageInterface> remainMessageMap = new HashMap<>();
        for (int i = 0; i < originalMessages.length; i++) {
            if (originalMessages[i] instanceof EmojiMessageInterface) {
                for (int j = 0; j < remainCount; j++) {
                    if (remainEmojiIdList[j] == ((EmojiMessageInterface) originalMessages[i]).getEmojiId()) {
                        remainMessageMap.put(originalMessages[i].getId(), originalMessages[i]);
                    }
                }
            } else {
                remainMessageMap.put(originalMessages[i].getId(), originalMessages[i]);
            }
        }
        int remainLength = processedNetwork.deleteColdEmoji(limit);
        assertEquals(remainCount, remainLength);
        MessageInterface[] processedMessages = processedNetwork.getMessages();
        int[] processedEmojiIdList = processedNetwork.getEmojiIdList();
        int[] processedEmojiHeatList = processedNetwork.getEmojiHeatList();
        assertEquals(remainCount, processedEmojiIdList.length);
        assertEquals(remainCount, processedEmojiHeatList.length);
        for (int i = 0; i < processedEmojiIdList.length; i++) {
            assertEquals(remainEmojiIdList[i], processedEmojiIdList[i]);
            assertEquals(remainEmojiHeatList[i], processedEmojiHeatList[i]);
        }
        assertEquals(remainMessageMap.size(), processedMessages.length);
        for (int i = 0; i < processedMessages.length; i++) {
            MessageInterface remainMessage = remainMessageMap.get(processedMessages[i].getId());
            MessageInterface processedMessage = processedMessages[i];
            assertEquals(remainMessage.getId(), processedMessage.getId());
            assertEquals(remainMessage.getType(), processedMessage.getType());
            assertEquals(remainMessage.getSocialValue(), processedMessage.getSocialValue());
            assertEquals(remainMessage.getClass(), processedMessage.getClass());
            assertTrue(remainMessage.getPerson1().equals(processedMessage.getPerson1()));
            if (remainMessage.getType() == 0) {
                assertTrue(remainMessage.getPerson2().equals(processedMessage.getPerson2()));
            } else {
                assertTrue(remainMessage.getTag().equals(processedMessage.getTag()));
            }
        }

    }

}