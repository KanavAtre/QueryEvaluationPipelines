package relop;

import global.RID;
import heap.HeapFile;
import index.HashIndex;
import relop.Tuple;

/**
 * The selection operator specifies which tuples to retain under a condition; in
 * Minibase, this condition is simply a set of independent predicates logically
 * connected by OR operators.
 */
public class Selection extends Iterator {
    // we need a scan, a schema, another iterator and its output, and a list if predicates such as WHERE ...
    //private Heapfile file = null;
    private Iterator iterator = null;
    private Predicate[] predicate = null;
    //private HashIndex index = null;
    //private RID rid = null;

    private Boolean isOpen = false;
    private Tuple nextTuple; 
    private Boolean prefetch;

  /**
   * Constructs a selection, given the underlying iterator and predicates.
   */
  public Selection(Iterator aIter, Predicate... aPreds) {
      this.iterator = aIter;
      this.predicate = aPreds;
      this.schema = iterator.getSchema();

      this.isOpen = true;
      this.prefetch = true;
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
      iterator.restart();
      prefetch = true;
      nextTuple = null;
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
      iterator.close();
      isOpen = false;
  }

  /**
   * Returns true if there are more tuples, false otherwise.
   */
  public boolean hasNext() {
      //Need to reimplement this function

      if (!prefetch) {
        return nextTuple != null;  // already prefetched, reuse result
    }

    nextTuple = null;
    while (iterator.hasNext()) {
        Tuple candidate = iterator.getNext();
        for (int i = 0; i < predicate.length; i++) {
            if (predicate[i].evaluate(candidate)) {
                nextTuple = candidate;
                prefetch = false;   // bug
                return true;
            }
        }
    }
    prefetch = false;   // exhausted; cache the "no more tuples" answer too
    return false;
}


  /**
   * Gets the next tuple in the iteration.
   * 
   * @throws IllegalStateException if no more tuples
   */
  public Tuple getNext() {
    if (nextTuple == null) {
        throw new IllegalStateException("No more tuples");
    }
    Tuple out = nextTuple;
    nextTuple = null;
    prefetch = true;   // next hasNext() must compute again
    return out;
  }
    
      /**
       * while (iterator.hasNext()){

        Tuple curr = iterator.getNext();
        
        for (Predicate condition : predicate) {
            if (condition.evaluate(curr)){
                return curr;
            }
            else{
                curr = iterator.getNext();
            }
        }
      }

      if (!iterator.hasNext()){
        throw new IllegalStateException("No More Tuples left to scan");
      }
       * 
       */
      
      

      /**
       * for (Predicate item : predicate) {
        Tuple curr = iterator.getNext();
        if (item.evaluate(curr)){
            return curr;
        }
        else{
            iterator.getNext();
        }
      }
       * 
       */
  }
// public class Selection extends Iterator
