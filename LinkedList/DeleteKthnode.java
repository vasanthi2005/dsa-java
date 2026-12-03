// Delete the kth node of a linked list (1-indexed)
//
// THE IDEA: to remove a node you don't touch it — you change the pointer of
//   the node BEFORE it to skip over it.
//       prev -> target -> rest        becomes        prev -> rest
//   So you walk to the node just before position k, holding both `prev` and
//   `node`, then do prev.next = node.next.
//
// WALKING WITH TWO POINTERS:
//     ListNode node = head, prev = null;
//     int count = 1;
//     while (count != k) { prev = node; node = node.next; count++; }
//   `prev` trails one step behind `node`. When the loop stops, node is the
//   one to delete and prev is the one whose pointer must be redirected.
//
// k == 1 IS A SPECIAL CASE and my first version got it wrong.
//   count starts at 1, so the loop never runs and prev == node == head. Then
//   prev.next = node.next is head.next = head.next — a no-op, and the first
//   node survives.
//   THE FIRST NODE HAS NO PREDECESSOR, so there's no pointer to redirect.
//   Handle it the deleteHead way — return a different starting point:
//       if (k == 1) return head.next;
//
//   (This head special-case keeps recurring in linked lists. The usual way to
//    avoid it is a DUMMY NODE — a fake node glued in front of the real head,
//    so the first node has a predecessor like everyone else. Worth knowing
//    the name; it'll come up.)
//
// GUARDS:
//     head == null          → nothing to delete
//     k past the list end   → node becomes null partway and node.next throws
//   Null checks come FIRST in the && — short-circuit ordering.
//
// ARRAY CONTRAST: deleting from the middle of an array means shifting
//   everything after it, O(n) of actual work. Here it's one pointer
//   assignment — the walk is what costs O(n), not the deletion.
//
// Time: O(k), Space: O(1)
package LinkedList;

public class DeleteKthnode {
    public ListNode deleteKthNode(ListNode head, int k) {
        if (head == null)
            return null;
        if (k == 1)
            return head.next;

        ListNode node = head;
        ListNode prev = null;
        int count = 1;

        while (count != k && node != null) {
            prev = node;
            node = node.next;
            count++;
        }

        if (node == null)
            return head; // k is past the end — nothing to do

        prev.next = node.next;
        return head;
    }
}
