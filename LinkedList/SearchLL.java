public class SearchLL {
    public boolean searchKey(ListNode head, int key) {
        ListNode node = head;
        while (node != null) {
            if (node.data == key)
                return true;
            node = node.next;
        }
        return false;
    }
}
