public class DeleteTailDLL {
    public ListNode deleteTail(ListNode head) {
        ListNode node = head;
        if (head == null)
            return null;
        if (head.next == null)
            return null;
        while (node.next != null) {
            node = node.next;
        }
        node.prev.next = null;
        node.prev = null;
        return head;
    }
}
