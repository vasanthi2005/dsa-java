public class InsertBeforeNode {
    public void insertBeforeGivenNode(ListNode node, int X) {
        ListNode curr = new ListNode(X);
        curr.prev = node.prev;
        curr.next = node;
        curr.prev.next = curr;
        curr.next.prev = curr;
    }
}
