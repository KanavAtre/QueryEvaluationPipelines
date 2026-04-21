package relop;

import org.apache.commons.collections.functors.TruePredicate;

import global.RID;
import global.SearchKey;
import heap.HeapFile;
import heap.HeapScan;
import index.BucketScan;
import index.HashIndex;
import index.HashScan;

/**
 * Wrapper for hash scan, an index access method.
 */

public class KeyScan extends Iterator {

    private HeapFile file = null;
    //private HashScan scan = null;
    private HashIndex index = null;
    private HashScan scan = null;
    private SearchKey key = null;
    //private BucketScan scan = null;

    private RID rid = null;
    private boolean isOpen;

  /**
   * Constructs an index scan, given the hash index and schema.
   */
  public KeyScan(Schema aSchema, HashIndex aIndex, SearchKey aKey, HeapFile aFile) {
      this.schema = aSchema;
      this.index = aIndex;
      this.key = aKey;
      this.file = aFile;
      this.scan = aIndex.openScan(aKey);

      //rid = new RID();
      isOpen = true;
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
      //Close the iterator and open again.
    scan.close();
    scan = index.openScan(key);
  }

  /**
   * Returns true if the iterator is open; false otherwise.
   */
  public boolean isOpen() {
      return isOpen();
  }

  /**
   * Closes the iterator, releasing any resources (i.e. pinned pages).
   */
  public void close() {
    scan.close();
    isOpen = false;
  }

  /**
   * Returns true if there are more tuples, false otherwise.
   */
  public boolean hasNext() {
      return scan.hasNext();
  }

  /**
   * Gets the next tuple in the iteration.
   * mvn -DtrimStackTrace=false test
   * @throws IllegalStateException if no more tuples
   */
  public Tuple getNext() {
      this.rid = scan.getNext();
      byte [] records = file.selectRecord(this.rid);
      return new Tuple(schema, records);
      //System.out.println(testing);
  }

} // public class KeyScan extends Iterator
