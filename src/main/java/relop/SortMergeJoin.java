package relop;

import global.AttrType;
import global.SearchKey;
import heap.HeapFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.print.DocFlavor.INPUT_STREAM;

public class SortMergeJoin extends Iterator {

    private Iterator iter1;
    private Iterator iter2;
    private int joincol1;
    private int joincol2;

    private List<Tuple> sorted1;
    private List<Tuple> sorted2;

    private Schema schema1;
    private Schema schema2;


    private int i;       
    private int j;    
    private int mark;   

    private Tuple nextTuple;
    private Boolean prefetch;
    private Boolean isOpen;


    public SortMergeJoin(Iterator aIter1, Iterator aIter2, int aJoinCol1, int aJoinCol2) {
        this.iter1 = aIter1;
        this.iter2 = aIter2;
        this.joincol1 = aJoinCol1;
        this.joincol2 = aJoinCol2;

        this.isOpen = true;
        this.prefetch = true;

        this.nextTuple = null;

        this.schema1 = iter1.getSchema();
        this.schema2 = iter2.getSchema();
        this.sorted1 = materializeAndSort(iter1, schema1, joincol1);
        this.sorted2 = materializeAndSort(iter2, schema2, joincol2);

        this.setSchema(Schema.join(iter1.getSchema(), iter2.getSchema()));


        this.i = 0;
        this.j = 0;
        this.mark = -1;
    }

    /**
     * Gives a one-line explanation of the iterator, repeats the call on any
     * child iterators, and increases the indent depth along the way.
     */
    public void explain(int depth) {
        throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Restarts the iterator, i.e. as if it were just constructed.
     */
    public void restart() {
        this.i = 0;
        this.j = 0;
        this.mark = -1;
        this.prefetch = true;
        this.nextTuple = null;
        this.isOpen = true;
    }

    /**
     * Returns true if the iterator is open; false otherwise.
     */
    public boolean isOpen() {
        return isOpen;
    }

    /**
     * Closes the iterator, releasing any resources (i.e. pinned pages).
     */
    public void close() {
         if (isOpen) {
            if (iter1 != null) iter1.close();
            if (iter2 != null) iter2.close();
            isOpen = false;
        }
    }

    /**
     * Returns true if there are more tuples, false otherwise.
     */
    public boolean hasNext() {
        if (!isOpen) return false;
        if (prefetch) {
            findNext();
            prefetch = false;
        }
        return nextTuple != null;
    }


    private void findNext() {
        nextTuple = null;

        while (i < sorted1.size()) {
            if (mark == -1) {
                while (i < sorted1.size() && j < sorted2.size() && k1(i) != k2(j)) {
                    if (k1(i) < k2(j)) {
                        i++;
                    }
                    else {
                        j++;
                    }
                }
                if (i >= sorted1.size() || j >= sorted2.size()) return;
                mark = j;
            }

            if (j < sorted2.size() && k1(i) == k2(j)) {
                nextTuple = buildJoinedTuple(sorted1.get(i), sorted2.get(j));
                j++;
                return;
            }

            // R-run done for current L tuple
            i++;
            if (i < sorted1.size() && k1(i) == k2(mark)) {
                j = mark;
            } else {
                mark = -1;
            }
        }
    }

    /**
     * Gets the next tuple in the iteration.
     *
     * @throws IllegalStateException if no more tuples
     */
    public Tuple getNext() {
        Tuple out = nextTuple;
        nextTuple = null;
        prefetch = true; // next call to hasNext() will compute the following match
        return out;
    }

    private static List<Tuple> materializeAndSort(final Iterator it, final Schema schema, final int col) {
        List<Tuple> list = new ArrayList<Tuple>();
        //it.restart();
        while (it.hasNext()) {
            Tuple t = it.getNext();
            list.add(new Tuple(schema, t.getData()));
        }
        list.sort(new Comparator<Tuple>() {
            @Override
            public int compare(Tuple a, Tuple b) {
                return Float.compare(keyOf(a, col), keyOf(b, col));
            }
        });
        return list;
    }

    private static float keyOf(Tuple t, int col) {
        // Works for both INTEGER and FLOAT join columns
        Object v = t.getField(col);
        if (v instanceof Integer) return ((Integer) v).floatValue();
        if (v instanceof Float)   return ((Float) v).floatValue();
        if (v instanceof Number)  return ((Number) v).floatValue();
        throw new IllegalStateException("Join column is not numeric: " + v);
    }

    private Tuple buildJoinedTuple(Tuple left, Tuple right) {
        int nLeft  = schema1.getCount();   
        int nRight = schema2.getCount();
        Object[] values = new Object[nLeft + nRight];
        for (int k = 0; k < nLeft; k++)  values[k]         = left.getField(k);
        for (int k = 0; k < nRight; k++) values[nLeft + k] = right.getField(k);
        return new Tuple(this.getSchema(), values);
    }

    private float k1(int idx) { return keyOf(sorted1.get(idx), joincol1); }
    private float k2(int idx) { return keyOf(sorted2.get(idx), joincol2); }


} // end class SortMergeJoin;
