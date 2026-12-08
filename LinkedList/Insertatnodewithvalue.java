// Insert a node with value X at the Kth position (1-indexed)
//
// THE IDEA: to splice a node in, you stand on the node BEFORE position K and
//   rewire two pointers.
//       prev -> rest          becomes        prev -> new -> rest
//
// ORDER OF THE TWO LINES MATTERS:
//     node1.next = node2.next;     // point the NEW node at what follows
//     node2.next = node1;          // THEN redirect the predecessor
//   Swap them and the rest of the list is lost — once node2.next points at
//   node1, there's nothing left telling you what used to come after.
//   RULE: attach the new node's forward pointer FIRST, break the old link
//   second.
//
// WALKING TO POSITION K-1:
//     int count = 1;                       // count tracks where node2 stands
//     while (count != K-1 && node2 != null) {
//         node2 = node2.next;
//         count++;
//     }
//   K-1, not K — you need the node BEFORE the insert point, because that's
//   the one whose pointer you change.
//
// THREE GUARDS, all learned the hard way:
//
//   1. K == 1 — inserting at the head. There IS no node before it, so there's
//      no pointer to redirect. Handle it separately:
//          if (K == 1) { node1.next = head; return node1; }
//      (The head special case AGAIN — deleteHead, deleteKthNode k=1,
//       deleteNodeWithValueX. A DUMMY NODE in front of head removes all of
//       them at once; worth switching to it soon.)
//
//   2. head == null — empty list, so the new node is the whole list.
//
//   3. K PAST THE END — the loop can exit with node2 == null, and node2.next
//      then throws.
//          if (node2 == null) return head;
//      THE HABIT: a loop with two exit conditions ends two different ways.
//      CHECK WHICH ONE HAPPENED before using the pointer. Same as the
//      delete-by-value loop, which exits either on finding X or on running
//      off the end.
//
// MISTAKE: forgot count++ — infinite loop. FOURTH TIME in a month (c++ in
//   graph colouring, the Sudoku digit loop, j++ in expression-add-operators).
//   WHEN A LOOP HAS A COUNTER, CHECK THE COUNTER MOVES.
//
// ListNode node = new ListNode(X) — `ListNode node;` alone only reserves a
//   name; `new` is what actually builds the object.
//
// Time: O(K), Space: O(1)
public class Insertatnodewithvalue {
    public ListNode insertAtKthPosition(ListNode head, int X, int K) {
        int count = 1;
        ListNode node1 = new ListNode(X);
        if (head == null)
            return node1;
        if (K == 1) {
            node1.next = head;
            return node1;
        }
        ListNode node2 = head;
        while (count != K - 1 && node2 != null) {
            node2 = node2.next;
            count++;
        }
        if (node2 == null)
            return head;
        node1.next = node2.next;
        node2.next = node1;
        return head;
    }
}
