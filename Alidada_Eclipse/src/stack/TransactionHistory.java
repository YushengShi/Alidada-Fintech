package stack;

import java.util.ArrayList;
import java.util.List;
import model.Transaction;

public class TransactionHistory {

    // using own stack ADT (LinkedStack) instead of built-in Java Stack
    // this class basically wraps a stack to keep track of past transactions
    private final StackInterface<Transaction> transactionStack;

    public TransactionHistory() {
        // init the stack so it's ready to store stuff
        this.transactionStack = new LinkedStack<>();
    }

    public void pushTransaction(Transaction t) {
        // pushing a null transaction doesn’t make sense so just block it
        if (t == null) {
            throw new IllegalArgumentException("Cannot push null transaction to history");
        }
        // put the transaction on top of the stack
        transactionStack.push(t);
    }

    public Transaction popTransaction() {
        // if stack empty then cannot pop (LIFO rule)
        if (transactionStack.isEmpty()) {
            throw new IllegalStateException("Cannot pop from empty stack");
        }
        // pop the latest transaction and return it
        return transactionStack.pop();
    }

    public Transaction peekTransaction() {
        // look at the latest transaction without removing
        if (transactionStack.isEmpty()) {
            throw new IllegalStateException("Nothing to peek");
        }
        return transactionStack.peek();
    }

    public boolean isEmpty() {
        // check if the internal stack is empty
        return transactionStack.isEmpty();
    }

    public int size() {
        // our LinkedStack has no size field so convert to list and count good for small demo data
        return toList().size();
    }

    public Transaction[] toArray() {
        // convert all history into normal Java array
        List<Transaction> list = toList();
        return list.toArray(new Transaction[0]);
    }

    public List<Transaction> toList() {
        // this method basically unpacks the stack into a list but since stack is LIFO, we have to temporarily pop everything out
        List<Transaction> result = new ArrayList<>();

        // temp stack to help us restore original order later
        LinkedStack<Transaction> temp = new LinkedStack<>();

        // pop items from main stack, store in result, also push into temp
        while (!transactionStack.isEmpty()) {
            Transaction t = transactionStack.pop();
            result.add(t);
            temp.push(t);   // temp stack now holds reversed order
        }

        // restore original stack order
        // pop from temp (reverse again) so push back to main stack
        while (!temp.isEmpty()) {
            transactionStack.push(temp.pop());
        }

        // now this has all transactions listed from newest to oldest
        return result;
    }
}
