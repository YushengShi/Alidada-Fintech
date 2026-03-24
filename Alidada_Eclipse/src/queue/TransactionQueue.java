package queue;

//import java.util.Queue;
import model.Transaction;
//import storage.AppState;

public class TransactionQueue {
	// Internal Node class for Queue structure implemented with Linked List
	private class Node {
		Transaction data;
		Node next;
		
		Node (Transaction data) {
			this.data = data;
			this.next = null;
		}
	}
	
	private Node head; // Front of queue (where we dequeue from)
	private Node tail; // Back of queue (where we enqueue from)
	private int numberOfEntries;
	
	public TransactionQueue() {
		head = null;
		tail = null;
		numberOfEntries = 0;
	}
	
	public void enqueue(Transaction t) {
		if (t == null) throw new IllegalArgumentException("Cannot enqueue a null transaction");
		Node newNode = new Node(t);
		if (tail == null) { // queue is empty
			head = newNode;
			tail = newNode;
		} else { // add to tail
			tail.next = newNode;
			tail = newNode;
		}
		numberOfEntries++;
		
		//appstate have transaction
		 storage.AppState.addTransaction(t);
	}
	
	public Transaction dequeue() {
		if (isEmpty()) throw new IllegalStateException("Queue is empty");
		Transaction t = head.data;
		head = head.next;
		
		if (head == null) { // if queue becomes empty, reset tail
			tail = null;
		}
		numberOfEntries--;
		return t;
	}
	
	public Transaction peek() {
		if (isEmpty()) throw new IllegalStateException("Empty queue");
		return head.data;
	}
	
	public boolean isEmpty() {
		return head == null;
	}
	
	public int size() {
		return numberOfEntries;
	}
	// use to test print the result
	public void printAll() {
        if (isEmpty()) {
            System.out.println("[Queue is empty]");
            return;
        }

        Node current = head;
        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
    }
	public java.util.List<Transaction> getAllTransactions() {
	    java.util.List<Transaction> list = new java.util.ArrayList<>();
	    Node current = head;

	    while (current != null) {
	        list.add(current.data);
	        current = current.next;
	    }

	    return list;
	}

}
