public class DeletewithKvalue {
    public ListNode deleteNodeWithValueX(ListNode head, int X) {
        if (head.data == X)
            return head.next;
        if (head == null)
            return null;
        ListNode node = head;
        ListNode prev = null;
        while (node != null && node.data != X) {
            prev = node;
            node = node.next;
        }
        if (node == null)
            return head;
        prev.next = node.next;
        return head;

    }
}
