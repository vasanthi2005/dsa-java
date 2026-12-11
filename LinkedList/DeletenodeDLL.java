// Delete a given node from a doubly linked list (head is NOT provided)
//
// NO SEARCHING. You're handed the node itself — it's already in your hand, so
//   there's nothing to walk to. My first attempt tried to loop and find it;
//   there was nothing to find.
//
// THIS ONLY WORKS BECAUSE IT'S DOUBLY LINKED. node.prev reaches the
//   predecessor, which is exactly what you'd otherwise have needed `head` for.
//   In a singly linked list this problem is genuinely hard — no way to look
//   backwards, and the trick is completely different.
//
// THE UNLINK — same two lines as deleteKthElement:
//     node.prev.next = node.next;
//     if (node.next != null) node.next.prev = node.prev;
//
// WHICH NEIGHBOURS EXIST:
//     node.prev  exists  unless it's the HEAD
//     node.next  exists  unless it's the TAIL
//   middle → both lines run
//   tail   → node.next is null, second line skipped; the first still makes
//            the predecessor the new tail
//   head   → node.prev is null, and nothing can be done: the only way to
//            change which node is first is to reassign `head`, which you
//            don't have. Guarded out. (These problems normally guarantee the
//            node isn't the head — check the statement.)
//
// EARLY RETURN vs GUARDED LINE — worth getting right:
//     if (node.next == null) return;        ← abandons EVERYTHING below
//     if (node.next != null) node.next...   ← skips only that one line
//   I used the return, so deleting the tail skipped the two detach lines and
//   the removed node kept prev pointing back into the list. The list was
//   still correct, but the node held a stale reference.
//   Use return when you want to stop; use an if around one statement when
//   you only want to skip that statement.
//
// void method — nothing to return, because `head` never changes.
//
// Time: O(1), Space: O(1) — no walk at all, which is the whole point.
public class DeletenodeDLL {
    public void deleteGivenNode(ListNode node) {
        if (node == null)
            return;
        if (node.prev == null)
            return;
        node.prev.next = node.next;
        if (node.next != null)
            node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }
}
