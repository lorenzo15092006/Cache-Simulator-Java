====================== ASSIGNMENT ================================================================

CacheSim is an individual Java project developed for the Data Structures and Algorithms 
course at the University of Padua. The goal of the assignment is to simulate the behavior 
of a cache memory C of k cells backed by a main memory M of n = 2^31 cells and compare the 
performance of two eviction policies over a sequence of memory access requests. When a 
requested memory cell is already stored in the cache, the access is a hit; otherwise, a 
cache miss occurs and the cell is placed into the lowest-index empty slot, or, if the cache 
is full, overwrites an existing cell selected by the policy. Under the LRU (Least Recently 
Used) policy, the simulator evicts the cell whose most recent access, counting both hits 
and misses, lies farthest in the past. Under the HASH policy, a miss on memory index l_j 
evicts the cell at index ((l_j mod p) mod k), where p = 2^19 - 1 = 524287. The program takes 
as command-line arguments the path to a file containing one non-negative integer access 
index per row and the cache size k, and outputs the total number of accesses, the number 
of cache misses for LRU, and the number of cache misses for HASH, followed by the final cache 
contents for LRU and HASH whenever k <= 20 (printing -1 for empty slots). Using only standard 
libraries from java.lang, java.io, and java.util, the algorithm must process each access in 
o(k) time to handle large instances such as 10^7 accesses with k = 10^5 well within one minute.
A grader file is also provided and can be used to test and verify the correctness of the code.

==================================================================================================

====================== CORE IMPLEMENTATION IDEAS AND DATA STRUCTURES =============================

	General Structure

I implemented the project by defining two separate classes (LRU and HASH) to simulate the 
respective cache eviction policies. This design allows the input file to be read only once
—handling all potential exceptions that may occur— and applies both policies simultaneously to 
each index read, halving I/O times. Both classes simulate a physical cache using an int[] array 
and use java.util.HashMap to look up elements in the cache in O(1) expected time. Furthermore, 
file reading is handled via a BufferedReader to avoid the performance overhead of a 
Scanner-based implementation. This architecture fully satisfies the o(k) per-operation time 
complexity constraint required by the project specifications.

	LRU Policy

To implement this eviction policy, I relied on a node-based Doubly Linked List to track the 
cache access history. In this case, the HashMap maps each memory index to its corresponding 
node in the list; besides references to the previous and next elements, each node stores the 
memory index and the associated cache cell index. If the memory element is present in the map, 
the corresponding node is moved to the front of the list. If the element is not present in the 
map: when the cache has free cells, the element is added to the cache, the map is updated, and 
a new node is inserted at the front of the list; when the cache is full, the last element of the 
list is removed to retrieve the cache cell to overwrite, after which the cache and the map are 
updated and the node is placed at the front of the list (overwriting and reusing the node just 
removed). The entire replacement process runs in O(1) expected time.

	HASH Policy

In this case, the HashMap maps each memory index to its corresponding physical cache cell. If the 
memory element is not present in the map and the cache is full, the algorithm computes the index 
of the cell to replace, overwrites it with the new value, and updates the map. The entire 
replacement process runs in O(1) expected time.

==================================================================================================

====================== COMPILATION AND EXECUTION =================================================

javac Grader.java
java Grader

==================================================================================================