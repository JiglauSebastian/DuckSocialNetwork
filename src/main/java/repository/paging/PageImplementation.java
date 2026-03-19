package repository.paging;

import java.util.List;
import java.util.stream.Stream;

public class PageImplementation<E> implements Page<E> {
    private List<E> content;
    private int totalElementCount;

    public PageImplementation(List<E> content, int totalElementCount) {
        this.content = content;
        this.totalElementCount = totalElementCount;
    }

    @Override
    public Stream<E> getContent() {
        return content.stream();
    }

    @Override
    public int getTotalElementCount() {
        return totalElementCount;
    }
}
