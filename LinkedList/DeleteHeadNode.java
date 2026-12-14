public class DeleteHeadNode {
    public ListNode deleteHead(ListNode head) {
        if (head == null || head.next == null)
            return null;
        ListNode temp = head;
        head = head.next;
        head.prev = null;
        temp.next = null;
        return head;
    }
}
