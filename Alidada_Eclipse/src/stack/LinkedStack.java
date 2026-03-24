package stack;

import java.util.EmptyStackException;

public class LinkedStack<T> implements StackInterface<T> {

    private Node topNode;  
    // topNode = pointer to the top item in the stack (LIFO)

    public LinkedStack() {
        topNode = null;  
        // start with an empty stack (no nodes yet)
    }

    // Node used for the linked structure
    private class Node {
        private T data;      // actual value stored
        private Node next;   // pointer to the node below it

        private Node(T data, Node next) {
            this.data = data;
            this.next = next; // link to previous top
        }
    }

    @Override
    public void push(T newEntry) {
        // create a new node and put it on top
        // next = old topNode so it stacks up
        topNode = new Node(newEntry, topNode);
    }

    @Override
    public T pop() {
        // pop means remove the top node and return its data
        if (isEmpty()) throw new EmptyStackException();

        T result = topNode.data; // save value
        topNode = topNode.next;  // move pointer down one node

        return result;
    }

    @Override
    public T peek() {
        // just look at the top value without removing it
        if (isEmpty()) throw new EmptyStackException();
        return topNode.data;
    }

    @Override
    public boolean isEmpty() {
        // stack empty when topNode points to nothing
        return topNode == null;
    }

    @Override
    public void clear() {
        // clear stack simply by dropping reference to top
        topNode = null;
    }
}
