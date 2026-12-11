// Delete the kth node of a DOUBLY linked list (1-indexed)
//
// EVERY UNLINK TOUCHES TWO POINTERS. In a singly linked list you redirect one
//   pointer; here the node has two neighbours and each needs telling.
//     node.prev.next = node.next;      // the one before: look past me
//     node.next.prev = node.prev;      // the one after:  look back past me
//
//   PEOPLE HOLDING HANDS: Amy — Ben — Cal. For Ben to leave, Amy lets go of
//   Ben and takes Cal's hand, AND Cal lets go of Ben and takes Amy's.
//   Two instructions, because two people know about the relationship.
//
// EITHER NEIGHBOUR CAN BE MISSING — guard each side separately:
//     node.next == null  → deleting the TAIL. Nobody stands after you, so
//                          there's no one to give the second instruction to.
//                          null.prev crashes.
//          if (node.next != null) node.next.prev = node.prev;
//     node.prev          → safe here, because k == 1 already returned, so
//                          there is always a predecessor.
//
// k == 1 — DELETING THE HEAD, and it has a second half people miss:
//     head = node.next;                   // point head somewhere new
//     if (head != null) head.prev = null; // and tell that node it's first now
//   `head` is NOT a special object — it's a variable pointing at an ordinary
//   node, which has data/prev/next like any other. What makes a node the head
//   is that its prev is null.
//   Reassigning head alone leaves node 2 still claiming node 1 comes before
//   it. The `if` is because a one-node list leaves head null.
//
//   RULES THE LIST MUST OBEY (your code has to keep them true — they don't
//   hold by themselves):
//       head.prev == null
//       tail.next == null
//       node.next.prev == node,  for every node
//   Move a pointer → check whether its partner needs moving too.
//
// k PAST THE END — the loop exits with node == null and node.prev crashes:
//       if (node == null) return head;
//   Two-exit habit again: the loop stops either at position k or at the end
//   of the list, and the next line has to know which.
//
// node.prev = null; node.next = null; fully detaches the removed node. Not
//   needed for the list to be correct, but tidy, and some judges check it.
//
// Time: O(k), Space: O(1)
public class DeleteKtheleDLL {
    public ListNode deleteKthElement(ListNode head, int k) {
        ListNode node = head;
        if (head == null)
            return null;
        if (k == 1) {
            head = node.next;
            if (head != null)
                head.prev = null;
            return head;
        }
        int count = 1;
        while (node != null && count != k) {
            node = node.next;
            count++;
        }
        if (node == null)
            return head;
        node.prev.next = node.next;
        if (node.next != null)
            node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
        return head;

    }
}
