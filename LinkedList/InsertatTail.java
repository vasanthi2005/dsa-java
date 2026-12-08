public class InsertatTail {
    public ListNode insertAtTail(ListNode head, int X) {
        ListNode node1 = new ListNode(X);
        if (head == null)
            return node1;
        ListNode node2 = head;
        while (node2.next != null) {
            node2 = node2.next;
        }
        node2.next = node1;
        return head;
    }
}
