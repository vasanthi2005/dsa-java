// Insert a node with value X BEFORE the tail of a doubly linked list
//
// FIND THE SECOND-TO-LAST NODE — that's the one you insert after:
//     while (node1.next.next != null) node1 = node1.next;
//   Stops when node1.next IS the tail, so node1 is its predecessor.
//   The double dereference is safe because head.next != null was already
//   checked above, so there are at least two nodes.
//
//     singly, delete tail:  while (node.next.next != null)   same condition,
//                                                            same reason
//     full traversal:       while (node != null)
//     stop at tail:         while (node.next != null)
//   The question each time: which node do I need to be STANDING on?
//
// FOUR ASSIGNMENTS FOR ONE INSERTION — every DLL link is two-way, and there
//   are two links to make:
//     node.prev = node1;          // new → predecessor
//     node.next = node1.next;     // new → tail
//     node1.next = node;          // predecessor → new
//     node.next.prev = node;      // tail → new
//
//   ORDER MATTERS: node.next = node1.next must come BEFORE
//   node1.next = node. Reverse them and node1.next already points at the new
//   node, so the tail is lost — nothing remembers what used to come next.
//   RULE: capture the forward pointer before you overwrite it.
//
// EDGE CASES:
//   head == null       → return node, it's the whole list
//   single node        → that node is BOTH head and tail, so "before the
//                        tail" means "before the head":
//                            head.prev = node; node.next = head; return node;
//   (node.prev stays null, correct for a new head.)
//
// Time: O(n), Space: O(1)
class Solution {
    public ListNode insertBeforeTail(ListNode head, int X) {
        ListNode node=new ListNode(X);
        ListNode node1=head;
        if(head==null) return node;
        if(head.next==null)
        {
            head.prev=node;
            node.next=head;
            head=node;
            return head;
        }
        while(node1.next.next!=null)
        {
            node1=node1.next;
        }
        node.prev=node1;
        node.next=node1.next;
        node1.next=node;
        node.next.prev=node;
        return head;


    }
}
