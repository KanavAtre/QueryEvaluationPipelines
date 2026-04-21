package relop;


/**
 * The projection operator extracts columns from a relation; unlike in
 * relational algebra, this operator does NOT eliminate duplicate tuples.
 */
public class Projection extends Iterator {

    private Iterator iterator;
    private Integer[] fields;
    private Boolean isOpen;
    private Tuple nextTuple;
    private boolean nextTupleIsConsumed;

  /**
   * Constructs a projection, given the underlying iterator and field numbers.
   */
  public Projection(Iterator aIter, Integer... aFields) {
      this.iterator = aIter;
      //this.schema = iterator.getSchema();
      this.isOpen = true;
      this.fields = aFields; // Fields are the index numbers that we want to show in the output 

      Schema childSchema = iterator.getSchema();
      Schema newSchema = new Schema(fields.length);

      for (int i = 0; i < fields.length; i++){  
        newSchema.initField(i, childSchema, fields[i]);
      }

      this.schema = newSchema;
      nextTuple = new Tuple(newSchema);
      this.nextTupleIsConsumed = true;
      //this.prefetch = true;
  }

  /**
   * Gives a one-line explanation of the iterator, repeats the call on any
   * child iterators, and increases the indent depth along the way.
   */
  public void explain(int depth) {
      System.out.println("Iterator");;
  }

  /**
   * Restarts the iterator, i.e. as if it were just constructed.
   */
  public void restart() {
      iterator.restart();
      nextTupleIsConsumed = true;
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
      //Main logic

      // Need to scan through the iterator, see the output tuples, and select only the ones with given field nums

      // Also need to think about chaning the schema of the output tuple.@interface

    if (!nextTupleIsConsumed) {
        return true;
    }
    if (!iterator.hasNext()) {
        return false;
    }
    nextTuple = iterator.getNext();
    nextTupleIsConsumed = false;
    return true;
  }

  /**
   * Gets the next tuple in the iteration.
   * 
   * @throws IllegalStateException if no more tuples
   */
  public Tuple getNext() {
    if (nextTupleIsConsumed && !hasNext()) {
        throw new IllegalStateException("No more tuples");
    }
    Tuple out = new Tuple(this.schema);
    for (int i = 0; i < fields.length; i++) {
        out.setField(i, nextTuple.getField(fields[i]));
    }
    nextTupleIsConsumed = true;
    return out;
}
} // public class Projection extends Iterator
