import com.oocourse.elevator1.PersonRequest;

import java.util.Comparator;

public class PrInComparator implements Comparator<PersonRequest> {
    @Override
    public int compare(PersonRequest pr1, PersonRequest pr2) {
        // 首先按优先级排序（数字小的优先）
        return pr1.getPriority() - pr2.getPriority();
    }
}
