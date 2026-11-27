import java.util.*;
import java.io.*;

public class cacheSim
{
    private static class DoublyLinkedList
	{
		private Node head;
		private Node tail;
		
		public DoublyLinkedList()
		{
			makeEmpty();
		}
		
		public void makeEmpty()
		{
			head = new Node();
			tail = new Node();
			head.setNext(tail);
			tail.setPrev(head);
		}
		
		public boolean isEmpty()
		{
			return head.getNext() == tail;
		}
		
		public void addFirst(Node n)
		{
			n.setPrev(head);
			n.setNext(head.getNext());
			(head.getNext()).setPrev(n);
			head.setNext(n);
		}
		
		public void remove(Node n)
		{
			(n.getPrev()).setNext(n.getNext());
			(n.getNext()).setPrev(n.getPrev());
		}
		
		public Node removeLast()
		{
			if(isEmpty())
			{
				return null;
			}
			Node temp = tail.getPrev();
			remove(temp);
			return temp;
		}
		
		public static class Node
		{
			private int m_index;
			private int c_index;
			private Node next;
			private Node prev;
			
			public Node()
			{
				m_index = -1;
				c_index = -1;
				next = null;
				prev = null;
			}
			
			public Node(int m, int c)
			{
				m_index = m;
				c_index = c;
				next = null;
				prev = null; 
			}
			
			public int getMindex()
			{
				return m_index;
			}
			
			public int getCindex()
			{
				return c_index;
			}
			
			public Node getNext()
			{
				return next;
			}
			
			public Node getPrev()
			{
				return prev;
			}
			
			public void setMindex(int m)
			{
				m_index = m;
			}
			
			public void setCindex(int c)
			{
				c_index = c;
			}
			
			public void setNext(Node n)
			{
				next = n;
			}
			
			public void setPrev(Node p)
			{
				prev = p;
			}
		}
	}
	
	private static class LRU
	{
		private DoublyLinkedList list;
		private int[] c;
		private int csize;
		private int NO_JAVA_REHASH_DIM;
		private HashMap<Integer, DoublyLinkedList.Node> map;
		private int hit;
		private int miss;
		private static final int MAX_C_DIM_PRINT = 20;
		
		public LRU(int k)
		{
			c = new int[k];
			for(int i = 0; i < k; i++)
			{
				c[i] = -1;
			}
			csize = 0;
			list = new DoublyLinkedList();
			NO_JAVA_REHASH_DIM = (int) (k / 0.75) + 1;
			map = new HashMap<>(NO_JAVA_REHASH_DIM);
			hit = 0;
			miss = 0;
		}
		
		public boolean isFull()
		{
			return csize == c.length;
		}	
		
		public void useIndex(int index)
		{
			DoublyLinkedList.Node node = map.get(index);
			if(node != null)
			{
				hit++;
				list.remove(node);
				list.addFirst(node);
			}
			else
			{
				miss++;
				if(isFull())
				{
					DoublyLinkedList.Node n = list.removeLast();
					int i = n.getCindex();
					map.remove(n.getMindex());
					c[i] = index;
					n.setMindex(index);
					map.put(index, n);
					list.addFirst(n);
				}
				else
				{
					c[csize] = index;
					DoublyLinkedList.Node n = new DoublyLinkedList.Node(index, csize);
					map.put(index, n);
					list.addFirst(n);
					csize++;
				}
			}
		}
		
		public int getMisses()
		{
			return miss;
		}
		
		public void printLRU()
		{
			if(c.length <= MAX_C_DIM_PRINT)
			{
				for(int i = 0; i < c.length; i++)
				{
					System.out.println(c[i]);
				}
			}
		}
	}
	
	private static class HASH
	{
		private int[] c;
		private int csize;
		private int NO_JAVA_REHASH_DIM;
		private HashMap<Integer, Integer> map;
		private int hit;
		private int miss;
		private static final int P = 524287;
		private static final int MAX_C_DIM_PRINT = 20;
		
		public HASH(int k)
		{
			c = new int[k];
			for(int i = 0; i < k; i++)
			{
				c[i] = -1;
			}
			csize = 0;
			NO_JAVA_REHASH_DIM = (int) (k / 0.75) + 1;
			map = new HashMap<>(NO_JAVA_REHASH_DIM);
			hit = 0;
			miss = 0;
		}
		
		public boolean isFull()
		{
			return csize == c.length;
		}			
		
		public void useIndex(int index)
		{
			if(map.containsKey(index))
			{
				hit++;
			}
			else
			{
				miss++;
				if(isFull())
				{
					int c_remove = (index % P) % c.length;
					int m_remove = c[c_remove];
					map.remove(m_remove);
					c[c_remove] = index;
					map.put(index, c_remove);
				}
				else
				{
					c[csize] = index;
					map.put(index, csize);
					csize++;
				}
			}
		}
		
		public int getMisses()
		{
			return miss;
		}
		
		public void printHASH()
		{
			if(c.length <= MAX_C_DIM_PRINT)
			{
				for(int i = 0; i < c.length; i++)
				{
					System.out.println(c[i]);
				}
			}
		}
	}
	
	public static void main(String args[])
	{
		try
		{
			if(args.length < 2)
			{
				System.out.println("Argomenti insufficienti!");
				System.exit(1);
			}
			String file_name = args[0];
			int k = Integer.parseInt(args[1]);
			if(k <= 0)
			{
				throw new IOException();
			}
			int requests = 0;
			LRU L = new LRU(k);
			HASH H = new HASH(k);
			try(BufferedReader bfr = new BufferedReader(new FileReader(file_name)))
			{
				String line;
				while((line = bfr.readLine()) != null)
				{
					line = line.trim();
					if(line.isEmpty())
					{
						continue;
					}
					int index = Integer.parseInt(line);
					if(index < 0)
					{
						throw new IOException();
					}
					L.useIndex(index);
					H.useIndex(index);
					requests++;
				}
			}
			System.out.println(requests);
			System.out.println(L.getMisses());
			System.out.println(H.getMisses());
			L.printLRU();
			H.printHASH();
		}
		catch(IOException e)
		{
			System.out.println("Argomento errato! " + e.getMessage());
			System.exit(1);
		}
		catch(NumberFormatException e)
		{
			System.out.println("Argomento errato! " + e.getMessage());
			System.exit(1);
		}
	}
} 