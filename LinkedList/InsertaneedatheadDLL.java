// Insert a node before the head of a doubly linked list (new node becomes head)
//
// TWO LINKS, because every connection in a DLL is TWO assignments:
//     node.next = head;         // new node points forward at the old head
//     node.next.prev = node;    // old head points backward at the new node
//     return node;              // the new node is the head now
//
//   node.next IS the old head, so that second line is the same as
//   head.prev = node — just reached through the node instead. Slightly safer,
//   since it can't go stale if `head` gets reassigned first.
//
// MY BUG — SELF-POINTING NODE:
//     head = node;          // head and node are now the SAME node
//     node.prev = head;     // so this says node.prev = node  ✗
//   Once you reassign head, the name `head` means the NEW node and the old
//   one is out of reach. Do the pointer work BEFORE reassigning, or reach the
//   old head through node.next.
//
// THE NEW HEAD'S prev SHOULD BE NULL — and already is. A fresh node starts
//   with null pointers, so there's nothing to set.
//
// EMPTY LIST needs nothing at all:
//     if (head == null) return node;
//   A single node with null prev and null next is a correct one-element list.
//
// THE HABIT TO BUILD: after writing `a.next = b`, ask whether `b.prev = a`
//   is also needed. I keep writing the forward link and dropping the
//   backward one.
//
// Time: O(1), Space: O(1)
public class InsertaneedatheadDLL {
    public ListNode insertBeforeHead(ListNode head, int data) {
        ListNode node = new ListNode(data);
        if (head == null)
            return node;
        node.next = head;
        node.next.prev = node;
        head = node;
        return head;

    }
}
