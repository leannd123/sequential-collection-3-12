public interface SequentialCollection<E> {

    int size();

    boolean isEmpty();

    E get(int index);

    E set(int index, E element);

    void add(E element);

    void add(int index, E element);

    E remove(int index);

    int indexOf(E element);

    boolean contains(E element);

    void clear();
}
