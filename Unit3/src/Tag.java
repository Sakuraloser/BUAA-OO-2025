import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.HashMap;

public class Tag implements TagInterface {
    private int id;
    private HashMap<Integer, PersonInterface> persons;
    private int sumAge;
    private int sumAgeSquare;
    // hw10
    private int sumValue;

    public Tag(int id) {
        this.id = id;
        this.persons = new HashMap<>();
        this.sumAge = 0;
        this.sumAgeSquare = 0;
        this.sumValue = 0;
    }

    public int getId() {
        return id;
    }

    public boolean equals(Object obj) {
        if (obj != null && obj instanceof TagInterface) {
            return ((TagInterface) obj).getId() == this.id;
        } else {
            return false;
        }
    }

    public void addPerson(PersonInterface person) {
        if (!hasPerson(person)) {
            for (PersonInterface in : persons.values()) {
                if (in.isLinked(person)) {
                    sumValue += in.queryValue(person) * 2;
                }
            }
            persons.put(person.getId(), person);
            sumAge += person.getAge();
            sumAgeSquare += person.getAge() * person.getAge();
        }
    }

    public boolean hasPerson(PersonInterface person) {
        return persons.containsKey(person.getId());
    }

    public int getValueSum() {
        return sumValue;
    }

    public void modifyValueSum(int id1, int id2, int value) {
        if (persons.get(id1).isLinked(persons.get(id2))) {
            sumValue -= persons.get(id1).queryValue(persons.get(id2)) * 2;
        }
        sumValue += value * 2;
    }

    public int getAgeMean() {
        if (persons.isEmpty()) {
            return 0;
        } else {
            return sumAge / persons.size();
        }
    }

    public int getAgeVar() {
        if (persons.isEmpty()) {
            return 0;
        } else {
            int mean = getAgeMean();
            return (sumAgeSquare - 2 * mean * sumAge + persons.size() * mean * mean) /
                    persons.size();
        }
    }

    public void delPerson(PersonInterface person) {
        if (hasPerson(person)) {
            for (PersonInterface in : persons.values()) {
                if (in.isLinked(person)) {
                    sumValue -= in.queryValue(person) * 2;
                }
            }
            persons.remove(person.getId());
            sumAge -= person.getAge();
            sumAgeSquare -= person.getAge() * person.getAge();
        }
    }

    public int getSize() {
        return persons.size();
    }

    public void addSocialValue(int num) {
        for (PersonInterface person : persons.values()) {
            person.addSocialValue(num);
        }
    }

    public void addMoney(int num) {
        for (PersonInterface person : persons.values()) {
            person.addMoney(num);
        }
    }

    public void addReceivedArticle(int id) {
        for (PersonInterface person : persons.values()) {
            ((Person) person).addReceivedArticle(id);
        }
    }

    public void addMessage(MessageInterface message) {
        for (PersonInterface person : persons.values()) {
            ((Person) person).addMessage(message);
        }
    }

}
