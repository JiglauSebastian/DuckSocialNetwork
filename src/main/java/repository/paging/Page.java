package repository.paging;

import java.util.stream.Stream;

public interface Page<E> {
    Stream<E> getContent();
    int getTotalElementCount();
}