package LinkedList;

public class Deletetail {
    public ListNode deleteTail(ListNode head) {
        // your code goes here
        if (head == null || head.next == null)
            return null;
        ListNode node = head;
        while (node.next.next != null) {
            node = node.next;
        }
        node.next = null;
        return head;

    }
}
