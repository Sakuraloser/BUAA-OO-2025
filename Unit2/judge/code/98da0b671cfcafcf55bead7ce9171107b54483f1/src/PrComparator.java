import com.oocourse.elevator1.PersonRequest;

import java.util.Comparator;

public class PrComparator implements Comparator<PersonRequest> {
    @Override
    public int compare(PersonRequest pr1, PersonRequest pr2) {
        // 首先按优先级排序（数字大的优先）
        return pr2.getPriority() - pr1.getPriority();
    }
}
