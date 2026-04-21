package relop;

import global.SearchKey;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;

/**
 * A extension to Java's hash table that allows duplicate keys.
 * http://mindprod.com/jgloss/hashtable.html
 */


@SuppressWarnings("unchecked")
class HashTableDup extends Hashtable {
	//This is the count for how many entries are inside HashTableDup inside one RunTime of 12 Tests
	public static int count=0;
	public static final int overloadCount=1100;


	/**
	 * Maps the specified key to the specified value in this hashtable.
	 */
	public void add(SearchKey key, Tuple value) {

		// to conserve RAM, duplicate values are either stored as single objects,
		// pairs in an array, or multiples in an ArrayList
		Object existing = get(key);
		if (existing == null) {

			// store the single value
			put(key, value);
			count++;
			System.out.println("Count is = " + count);
			if(count>overloadCount) throw new RuntimeException("HashTableDup Overload");

		} else if (existing instanceof Tuple) {

			// was a single object; make into a pair
			put(key, new Tuple[] { (Tuple) existing, value });
			count++;
			System.out.println("Count is = " + count);
			if(count>overloadCount) throw new RuntimeException("HashTableDup Overload");

		} else if (existing instanceof Tuple[]) {

			// was a pair; make into an ArrayList of 3
			ArrayList<Tuple> a = new ArrayList<Tuple>();
			a.addAll(Arrays.asList((Tuple[]) existing));
			a.add(value);
			put(key, a);
			count++;
			System.out.println("Count is = " + count);
			if(count>overloadCount) throw new RuntimeException("HashTableDup Overload");

		} else {

			// just add to tail end of existing ArrayList
			((ArrayList<Tuple>) existing).add(value);

		} // else

	} // public void add(SearchKey key, Tuple value)

	/**
	 * Returns the values to which the specified key is mapped in this hashtable.
	 */
	public Tuple[] getAll(SearchKey key) {

		// look up the key
		Object match = get(key);
		if (match == null) {

			// not found
			return null;

		} else if (match instanceof Tuple) {

			// return the single match
			return new Tuple[] { (Tuple) match };

		} else if (match instanceof Tuple[]) {

			// return the matches
			return (Tuple[]) match;

		} else {

			// convert ArrayList to Tuple[]
			ArrayList<Tuple> a = (ArrayList<Tuple>) match;
			return a.toArray(new Tuple[a.size()]);

		} // elsee

	} // public Tuple[] getAll(SearchKey key)

} // class HashTableDup extends Hashtable
