package ua.kpi.comsys.test2.implementation;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import ua.kpi.comsys.test2.NumberList;

public class NumberListImpl implements NumberList {

    private static final int RECORD_BOOK_NUMBER = 7;

    private static final int C3 = 2; 
    private static final int C5 = 4; 
    private static final int C7 = 0; 

    private static final int[] BASES = {10, 2, 3, 8, 16};
    private static final int BASE = BASES[C5];
    private static final int ADDITIONAL_BASE = BASES[(C5 + 1) % 5];

    private static class Node {
        byte value;
        Node prev;
        Node next;
        Node(byte v) { value = v; }
    }

    private Node head; 
    private int size;
    private final boolean circular;
    private final boolean doubly;


    public NumberListImpl() {
        if (C3 == 0) { circular = false; doubly = true; }
        else if (C3 == 1) { circular = true; doubly = false; }
        else { circular = true; doubly = true; } // C3 == 2
    }

    public NumberListImpl(File file) {
        this();
        if (file == null) return;
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                sb.append(line.trim());
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        parseDecimalString(sb.toString());
    }

    public NumberListImpl(String value) {
        this();
        parseDecimalString(value);
    }

    public void saveList(File file) {
        if (file == null) return;
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
            w.write(toDecimalString());
            w.flush();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void parseDecimalString(String decimal) {
        if (decimal == null) return;
        decimal = decimal.trim();
        if (decimal.isEmpty()) return;
        java.math.BigInteger val;
        try {
            val = new java.math.BigInteger(decimal);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid decimal number: " + decimal, ex);
        }
        if (val.signum() < 0) val = val.negate();
        clear();
        if (val.equals(java.math.BigInteger.ZERO)) {
            add((byte)0);
            return;
        }
        java.math.BigInteger b = java.math.BigInteger.valueOf(BASE);
        java.util.ArrayList<Byte> digits = new java.util.ArrayList<>();
        while (val.compareTo(java.math.BigInteger.ZERO) > 0) {
            java.math.BigInteger[] dr = val.divideAndRemainder(b);
            digits.add((byte)dr[1].intValue());
            val = dr[0];
        }
        for (int i = digits.size()-1; i>=0; --i) add(digits.get(i));
    }

    public static int getRecordBookNumber() {
        return RECORD_BOOK_NUMBER;
    }

    private java.math.BigInteger toBigInteger(int base) {
        java.math.BigInteger acc = java.math.BigInteger.ZERO;
        java.math.BigInteger b = java.math.BigInteger.valueOf(base);
        Node cur = head;
        for (int i = 0; i < size; i++) {
            acc = acc.multiply(b).add(java.math.BigInteger.valueOf(Byte.toUnsignedInt(cur.value)));
            cur = cur.next;
            if (circular && cur == head) break;
            if (cur == null) break;
        }
        return acc;
    }

    private static NumberListImpl fromBigInteger(java.math.BigInteger value, int base) {
        NumberListImpl res = new NumberListImpl();
        res.clear();
        if (value.compareTo(java.math.BigInteger.ZERO) < 0) value = value.negate();
        if (value.equals(java.math.BigInteger.ZERO)) { res.add((byte)0); return res; }
        java.math.BigInteger b = java.math.BigInteger.valueOf(base);
        java.util.ArrayList<Byte> digits = new java.util.ArrayList<>();
        while (value.compareTo(java.math.BigInteger.ZERO) > 0) {
            java.math.BigInteger[] dr = value.divideAndRemainder(b);
            digits.add((byte)dr[1].intValue());
            value = dr[0];
        }
        for (int i = digits.size()-1; i>=0; --i) res.add(digits.get(i));
        return res;
    }


    public NumberListImpl changeScale() {
        java.math.BigInteger val = toBigInteger(BASE);
        return fromBigInteger(val, ADDITIONAL_BASE);
    }


    public NumberListImpl additionalOperation(NumberList arg) {
        NumberListImpl b;
        if (arg instanceof NumberListImpl) b = (NumberListImpl)arg;
        else b = new NumberListImpl(arg.toString()); // attempt
        switch (C7) {
            case 0:
                return addNumberLists(this, b, BASE);
            default:
                return addNumberLists(this, b, BASE);
        }
    }

    private static NumberListImpl addNumberLists(NumberListImpl a, NumberListImpl b, int base) {
        java.math.BigInteger va = a.toBigInteger(base);
        java.math.BigInteger vb = b.toBigInteger(base);
        return fromBigInteger(va.add(vb), base);
    }

    public String toDecimalString() {
        java.math.BigInteger val = toBigInteger(BASE);
        return val.toString(10);
    }

    @Override
    public String toString() {
        if (head == null) return "";
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        for (int i = 0; i < size; i++) {
            int v = Byte.toUnsignedInt(cur.value);
            if (v < 10) sb.append((char)('0' + v));
            else sb.append((char)('A' + (v - 10)));
            cur = cur.next;
            if (circular && cur == head) break;
            if (cur == null) break;
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumberListImpl)) return false;
        NumberListImpl other = (NumberListImpl)o;
        if (this.size != other.size) return false;
        Node a = this.head; Node b = other.head;
        for (int i = 0; i < size; i++) {
            if (a.value != b.value) return false;
            a = a.next; b = b.next;
        }
        return true;
    }


    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public boolean contains(Object o) { return indexOf(o) != -1; }

    @Override
    public Iterator<Byte> iterator() {
        return new Iterator<Byte>() {
            Node cur = head;
            int iter = 0;
            @Override public boolean hasNext() { return iter < size; }
            @Override public Byte next() {
                byte v = cur.value;
                cur = cur.next;
                iter++;
                return v;
            }
            @Override public void remove() { throw new UnsupportedOperationException(); }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        Node cur = head; int i = 0;
        while (cur != null && i < size) {
            a[i++] = Byte.valueOf(cur.value);
            cur = cur.next;
            if (circular && cur == head) break;
        }
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException("toArray(T[] a) not implemented by assignment");
    }

    @Override
    public boolean add(Byte e) {
        byte v = (e == null) ? 0 : e;
        Node n = new Node(v);
        if (head == null) {
            head = n;
            size = 1;
            if (circular) {
                n.next = n;
                if (doubly) n.prev = n;
            }
            return true;
        }
        Node tail = head.prev != null ? head.prev : findTail();
        if (tail == null) tail = head;
        tail.next = n;
        if (doubly) {
            n.prev = tail;
            n.next = circular ? head : null;
        } else {
            n.next = circular ? head : null;
        }
        if (circular) head.prev = n;
        size++;
        return true;
    }

    private Node findTail() {
        if (head == null) return null;
        Node cur = head;
        for (int i = 1; i < size; i++) cur = cur.next;
        return cur;
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexOf(o);
        if (idx == -1) return false;
        remove(idx);
        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o: c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends Byte> c) {
        boolean changed = false;
        for (Byte b : c) changed |= add(b);
        return changed;
    }

    @Override
    public boolean addAll(int index, Collection<? extends Byte> c) {
        int i = index;
        boolean changed = false;
        for (Byte b : c) { add(i++, b); changed = true; }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o: c) while (remove(o)) changed = true;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node cur = head;
        int i = 0;
        while (i < size) {
            Node next = cur.next;
            if (!c.contains(Byte.valueOf(cur.value))) {
                remove(i);
                changed = true;
            } else i++;
            cur = next;
        }
        return changed;
    }

    @Override
    public void clear() {
        head = null;
        size = 0;
    }

    @Override
    public Byte get(int index) {
        checkIndex(index);
        return headAt(index).value;
    }

    @Override
    public Byte set(int index, Byte element) {
        checkIndex(index);
        Node n = headAt(index);
        byte old = n.value;
        n.value = (element == null) ? 0 : element;
        return old;
    }

    @Override
    public void add(int index, Byte element) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException();
        byte v = (element == null) ? 0 : element;
        Node n = new Node(v);
        if (head == null) {
            head = n; size = 1;
            if (circular) { n.next = n; if (doubly) n.prev = n; }
            return;
        }
        if (index == 0) {
            Node tail = findTail();
            n.next = head;
            if (doubly) { n.prev = circular ? tail : null; head.prev = n; }
            head = n; size++;
            if (circular) { tail.next = head; if (doubly) head.prev = tail; }
            return;
        }
        Node prev = headAt(index - 1);
        Node nxt = prev.next;
        prev.next = n;
        if (doubly) { n.prev = prev; n.next = nxt; if (nxt != null) nxt.prev = n; }
        else n.next = nxt;
        if (circular && index == size) { head.prev = n; if (doubly) n.next = head; }
        size++;
    }

    @Override
    public Byte remove(int index) {
        checkIndex(index);
        if (size == 1) {
            byte v = head.value;
            head = null; size = 0;
            return v;
        }
        if (index == 0) {
            Node tail = findTail();
            byte v = head.value;
            head = head.next;
            if (doubly) head.prev = circular ? tail : null;
            if (circular) tail.next = head;
            size--;
            return v;
        }
        Node prev = headAt(index - 1);
        Node cur = prev.next;
        prev.next = cur.next;
        if (doubly && cur.next != null) cur.next.prev = prev;
        if (circular && index == size - 1) head.prev = prev;
        size--;
        return cur.value;
    }

    @Override
    public int indexOf(Object o) {
        if (head == null) return -1;
        Node cur = head;
        for (int i = 0; i < size; i++) {
            if (Byte.valueOf(cur.value).equals(o)) return i;
            cur = cur.next;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        if (head == null) return -1;
        Node cur = head;
        int last = -1;
        for (int i = 0; i < size; i++) {
            if (Byte.valueOf(cur.value).equals(o)) last = i;
            cur = cur.next;
        }
        return last;
    }

    @Override
    public ListIterator<Byte> listIterator() { throw new UnsupportedOperationException(); }

    @Override
    public ListIterator<Byte> listIterator(int index) { throw new UnsupportedOperationException(); }

    @Override
    public List<Byte> subList(int fromIndex, int toIndex) { throw new UnsupportedOperationException(); }

    @Override
    public boolean swap(int index1, int index2) {
        checkIndex(index1); checkIndex(index2);
        if (index1 == index2) return true;
        Node a = headAt(index1), b = headAt(index2);
        byte t = a.value; a.value = b.value; b.value = t;
        return true;
    }

    @Override
    public void sortAscending() {
        if (size < 2) return;
        boolean swapped = true;
        while (swapped) {
            swapped = false;
            Node cur = head;
            for (int i = 0; i < size - 1; i++) {
                if (Byte.toUnsignedInt(cur.value) > Byte.toUnsignedInt(cur.next.value)) {
                    byte t = cur.value; cur.value = cur.next.value; cur.next.value = t;
                    swapped = true;
                }
                cur = cur.next;
            }
        }
    }

    @Override
    public void sortDescending() {
        if (size < 2) return;
        boolean swapped = true;
        while (swapped) {
            swapped = false;
            Node cur = head;
            for (int i = 0; i < size - 1; i++) {
                if (Byte.toUnsignedInt(cur.value) < Byte.toUnsignedInt(cur.next.value)) {
                    byte t = cur.value; cur.value = cur.next.value; cur.next.value = t;
                    swapped = true;
                }
                cur = cur.next;
            }
        }
    }

    @Override
    public void shiftLeft() {
        if (size <= 1) return;
        head = head.next;
    }

    @Override
    public void shiftRight() {
        if (size <= 1) return;
        head = (head.prev != null) ? head.prev : findTail();
    }

    private void checkIndex(int index) { if (index < 0 || index >= size) throw new IndexOutOfBoundsException(); }

    private Node headAt(int index) {
        checkIndex(index);
        Node cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur;
    }
}
