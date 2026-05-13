import com.oocourse.spec3.exceptions.AcquaintanceNotFoundException;
import com.oocourse.spec3.exceptions.PathNotFoundException;
import com.oocourse.spec3.exceptions.PersonIdNotFoundException;
import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.RedEnvelopeMessageInterface;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class Strategy {

    private Network network;

    public Strategy(Network network) {
        this.network = network;
    }

    public int getCoupleSum() {
        int coupleCount = 0;
        for (PersonInterface person : network.getPersons()) {
            if (!((Person) person).idIsolated()) {
                int p1 = person.getId();
                try {
                    int p2 = network.queryBestAcquaintance(p1);
                    if (network.queryBestAcquaintance(p2) == p1 && p1 < p2) {
                        coupleCount++;
                    }
                } catch (PersonIdNotFoundException | AcquaintanceNotFoundException e) {
                    continue;
                }
            }
        }
        return coupleCount;
    }

    public int getShortestPath(int id1, int id2) throws PathNotFoundException {
        if (id1 == id2) {
            return 0;
        }
        Queue<Integer> queue = new LinkedList<>();
        HashMap<Integer, Integer> distanceMap = new HashMap<>();

        queue.offer(id1);
        distanceMap.put(id1, 0);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            int currentDistance = distanceMap.get(current);

            for (int neighbor : network.getPerson(current).getAcquaintanceId()) {
                if (neighbor == id2) {
                    return currentDistance + 1;
                }
                if (!distanceMap.containsKey(neighbor)) {
                    distanceMap.put(neighbor, currentDistance + 1);
                    queue.offer(neighbor);
                }
            }
        }
        throw new PathNotFoundException(id1, id2);
    }

    public void sendMessage(MessageInterface message, Person person1, Person person2, Tag tag) {
        if (message.getType() == 0 && person1.getId() != person2.getId()) {
            person1.addSocialValue(message.getSocialValue());
            person2.addSocialValue(message.getSocialValue());
            if (message instanceof RedEnvelopeMessageInterface) {
                int money = ((RedEnvelopeMessageInterface) message).getMoney();
                person1.addMoney(-money);
                person2.addMoney(money);
            } else if (message instanceof ForwardMessageInterface) {
                person2.addReceivedArticle(((ForwardMessageInterface) message).getArticleId());
            } else if (message instanceof EmojiMessageInterface) {
                EmojiMessageInterface emojiMessage = (EmojiMessageInterface) message;
                int emojiId = emojiMessage.getEmojiId();
                network.emojiHeatRise(emojiId);
            }
            person2.addMessage(message);
        } else if (message.getType() == 1) {
            person1.addSocialValue(message.getSocialValue());
            tag.addSocialValue(message.getSocialValue());
            if (message instanceof RedEnvelopeMessageInterface && tag.getSize() > 0) {
                int i = ((RedEnvelopeMessageInterface) message).getMoney() / tag.getSize();
                person1.addMoney(-i * tag.getSize());
                tag.addMoney(i);
            } else if (message instanceof ForwardMessageInterface && tag.getSize() > 0) {
                tag.addReceivedArticle(((ForwardMessageInterface) message).getArticleId());
            } else if (message instanceof EmojiMessageInterface) {
                int emojiId = ((EmojiMessageInterface) message).getEmojiId();
                network.emojiHeatRise(emojiId);
            }
            tag.addMessage(message);
        }
    }
}
