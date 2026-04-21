package relop;

import global.RID;
import global.SearchKey;
import heap.HeapFile;
import index.HashIndex;
import index.BucketScan;

/**
 * Wrapper for bucket scan, an index access method.
 */
public class IndexScan extends Iterator {

    private BucketScan scan = null;
    //private Schema schema = null;
    private HashIndex index = null;
    private HeapFile file = null;
    private RID rid = null;
    private boolean isOpen = false;
    private SearchKey key = null;


  /**
   * Constructs an index scan, given the hash index and schema.
   */
  public IndexScan(Schema aSchema, HashIndex aIndex, HeapFile aFile) {
      this.schema = aSchema;
      this.index = aIndex;
      this.file = aFile;
      this.scan = index.openScan();
      this.isOpen = true;

      this.rid = new RID();
  }

  /**
   * Gives a one-line explaination of the iterator, repeats the call on any
   * child iterators, and increases the indent depth along the way.
   */
  public void explain(int depth) {
      throw new UnsupportedOperationException("Not implemented");
  }

  /**
   * Restarts the iterator, i.e. as if it were just constructed.
   */
  public void restart() {
      scan.close();
      index.openScan();
  }

  /**
   * Returns true if the iterator is open; false otherwise.
   */
  public boolean isOpen(){ 
    return isOpen;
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
   * 
   * @throws IllegalStateException if no more tuples
   */
  public Tuple getNext() {
      //System.out.println("reached here");
      if (!hasNext()) {
        throw new IllegalStateException("no more tuples");
      }
      this.rid = scan.getNext();
      byte [] records = file.selectRecord(this.rid);
      //this.key = new SearchKey(42);
      return new Tuple(this.schema, records);
  }

  /**
   * Gets the key of the last tuple returned.
   */
  public SearchKey getLastKey() {
      return scan.getLastKey();
  }

  /**
   * Returns the hash value for the bucket containing the next tuple, or maximum
   * number of buckets if none.
   */
  public int getNextHash(){ 
    throw new UnsupportedOperationException("Not implemented");
  }

} // public class IndexScan extends Iterator
