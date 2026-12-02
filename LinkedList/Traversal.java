
//
// THE SHAPE — this is the `for` loop of linked lists:
//     ListNode node = head;        // START
//     while (node != null) {       // CONDITION: am I standing on a real node?
//         result.add(node.data);   // the work
//         node = node.next;        // STEP forward
//     }
//   Start, condition, step — the same three parts as a for loop, written out.
//
// TWO CLASSIC TRAPS, both of which I hit:
//
//   1. FORGETTING node = node.next — infinite loop. This line is the i++ of
//      linked lists. Without it you stay on the first node forever.
//
//   2. while (node.next != null) STOPS ONE NODE EARLY.
//      Read it aloud: "keep going while there's a node AFTER me." On the last
//      node, next is null, so you exit BEFORE processing it.
//      while (node != null) means "keep going while I'm ON a real node" —
//      which includes the last one.
//
//      (node.next != null IS right when you deliberately want to stop at the
//       last node, e.g. to append something — but not for a full traversal.)
//
// Use a separate `node` variable rather than moving `head` itself. Losing the
//   head means losing the whole list — nothing else points to it.
//
// Don't forget `return result;` after the loop.
//
// Time: O(n), Space: O(n) for the output. 
package LinkedList;

public class Traversal {
    public List<Integer> traverse(ListNode head) {
        List<Integer> result = new ArrayList<>();
        ListNode node = head;
        while (node != null) {
            result.add(node.data);
            node = node.next;
        }
        return result;
    }
}
