// Convert an array (List<Integer>) to a doubly linked list
//
// DOUBLY LINKED LIST — one extra field per node:
//     singly:  data, next
//     doubly:  data, next, prev
//   Each node points forward AND backward. The head's prev is null; the
//   tail's next is null.
//
// BUILDING IT — carry a pointer to the node you just made:
//     head = new ListNode(arr.get(0));     // first node is the head
//     prev = head;                          // NOT null — the first node
//                                           // already exists
//     for (int i = 1; i < arr.size(); i++) {
//         ListNode node = new ListNode(arr.get(i));
//         prev.next = node;                 // link forward
//         node.prev = prev;                 // link backward
//         prev = node;                      // STEP
//     }
//
//   TWO ASSIGNMENTS PER LINK is the whole difference from a singly linked
//   list. Set only next and the backward chain is broken.
//
//   `prev = node;` is the step — the same job as node = node.next in a walk.
//   Forget it and every new node links back to the HEAD forever.
//
// START THE LOOP AT 1, not 0 — element 0 is already the head. (A for-each
//   can't skip the first element, so this needs an indexed for.)
//
// List<Integer>, NOT an array — different syntax:
//     arr.length → arr.size()      arr[0] → arr.get(0)
//
// Empty input → return null.
//
// Time: O(n), Space: O(n) for the list itself.

import java.util.List;

public class ArraytoDLL {
    public ListNode arrayToDoublyLinkedList(List<Integer> arr) {
        if (arr.size() == 0)
            return null;
        ListNode head = new ListNode(arr.get(0));
        ListNode prev = head;
        for (int i = 1; i < arr.size(); i++) {
            ListNode node = new ListNode(arr.get(i));
            prev.next = node;
            node.prev = prev;
            prev = node;
        }
        return head;

    }
}
