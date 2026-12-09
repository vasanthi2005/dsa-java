public class LengthLL {
    public int getLength(ListNode head) {
        if (head == null)
            return null;
        int count = 0;
        ListNode node = head;
        while (node != null) {
            node = node.next;
            count++;
        }
        return count;
    }
}
