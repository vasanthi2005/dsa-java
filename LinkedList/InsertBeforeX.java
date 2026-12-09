// Insert a node with value `val` BEFORE the node holding value X
//   (if X isn't in the list, change nothing)
//
// X IS A VALUE, NOT A POSITION. I first wrote this as a counted walk
//   (count != X-1), which is insertAtKthPosition — a different problem.
//   Read the signature: X is what you SEARCH for, val is what you INSERT.
//
// THE NEW IDEA — LOOK ONE NODE AHEAD:
//     while (node2.next != null && node2.next.data != X) node2 = node2.next;
//   You need to end up BEFORE the match, not on it, because the predecessor
//   is the node whose pointer you rewire. So you inspect node2.next.data,
//   not node2.data.
//
//   GUARD FIRST, then the thing it protects. node2.next.data is only safe
//   once you know node2.next exists. (I wrote `node2.next.data != X &&
//   node2 == null` — the second half is false immediately, so the loop never
//   ran at all.)
//
// CHECK HOW THE LOOP ENDED — it has two exits:
//     node2.next != null  → found it, node2 is the predecessor
//     node2.next == null  → walked off the end, X isn't in the list
//   So the after-loop check is `node2.next == null`, NOT `node2 == null` —
//   node2 itself never becomes null with this condition.
//
// THE HEAD CASE: the loop starts at head and only ever inspects head.next
//   onwards, so a list whose HEAD holds X never matches. [2,3] with X=2 would
//   return unchanged instead of [5,2,3].
//     if (head.data == X) { node1.next = head; return node1; }
//   (Head special case, FIFTH time this week. A dummy node removes it.)
//
// EMPTY LIST returns head (null), not a new node — X can't be found in an
//   empty list, and the problem says no match means no insertion.
//
// SPLICE ORDER:
//     node1.next = node2.next;     // new node points at what follows
//     node2.next = node1;          // THEN redirect the predecessor
//   Reversed, the rest of the list is lost.
//
// Time: O(n), Space: O(1)

public ListNode insertBeforeX(ListNode head, int X, int val) {
    ListNode node1 = new ListNode(val);
    if (head == null) return null;

    if (head.data == X) {
        node1.next = head;
        return node1;
    }

    ListNode node2 = head;
    while (node2.next != null && node2.next.data != X) {
        node2 = node2.next;
    }

    if (node2.next == null) return head;      // X not found

    node1.next = node2.next;
    node2.next = node1;
    return head;
}