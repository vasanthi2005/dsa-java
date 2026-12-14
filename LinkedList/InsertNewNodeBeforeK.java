/* ============================================================================
 * INSERT A NEW NODE BEFORE THE Kth POSITION  —  Doubly Linked List
 * ============================================================================
 *
 * PROBLEM
 *   Given the head of a doubly linked list, a value X and a 1-based position K,
 *   insert a new node holding X so that it sits immediately BEFORE the node
 *   currently at position K. Return the (possibly new) head.
 *
 *   Note it is a POSITION, not a value. The earlier insertBeforeX problem gave
 *   you a value to search for; this one gives you a count to walk. Read the
 *   parameter names before writing anything — that confusion is already on the
 *   redo list once.
 *
 * ----------------------------------------------------------------------------
 * THE SHAPE OF IT
 *
 *   Walk K-1 steps to land ON the Kth node, then splice the new node into the
 *   gap between it and the node behind it.
 *
 *   In a singly linked list you would stop one node EARLY, because you cannot
 *   look backwards. Here you have prev pointers, so you stop ON the target and
 *   reach backwards through node1.prev. That is the whole advantage of a DLL —
 *   use it rather than carrying a trailing pointer out of habit.
 *
 * ----------------------------------------------------------------------------
 * WHY K == 1 IS ITS OWN BRANCH
 *
 *   Inserting before position 1 means becoming the new head. There is no node
 *   behind position 1 to rewire, so the general four-pointer code would
 *   dereference a null prev. Hence the early branch.
 *
 *       node.next = head;        // new node points at the old head
 *       head = node;             // new node IS the head now
 *       node.next.prev = node;   // old head points back at it
 *
 *   node.prev stays null, which is correct for a head.
 *
 *   (A dummy head node would delete this entire branch — the head stops being
 *   special because there is always a node in front of it. That is the pattern
 *   worth 20 minutes of your time; it has now cost you a special case six
 *   times in two weeks.)
 *
 * ----------------------------------------------------------------------------
 * THE SPLICE — FOUR WRITES, AND THE ORDER MATTERS
 *
 *   Before:    [A] <-> [node1] ...            (node1 is the Kth node, A is its prev)
 *   After:     [A] <-> [new] <-> [node1] ...
 *
 *       node.prev = node1.prev;   // 1. new looks back at A
 *       node.next = node1;        // 2. new looks forward at node1
 *       node.prev.next = node;    // 3. A looks forward at new
 *       node.next.prev = node;    // 4. node1 looks back at new
 *
 *   Writes 1 and 2 must come first. Lines 3 and 4 read node.prev and node.next
 *   to find the neighbours — if you rewired A first, you would have already
 *   destroyed the only route back to it.
 *
 *   Rule of thumb for DLL splices: point the NEW node at its neighbours first,
 *   then let the neighbours point at it. Never the reverse.
 *
 *   node1.prev is guaranteed non-null here, because reaching this code means
 *   K >= 2, so node1 is the second node or later. That is a real guarantee from
 *   the K==1 branch above, not luck.
 *
 * ----------------------------------------------------------------------------
 * WALKTHROUGH      list = 10 <-> 20 <-> 30,  X = 99,  K = 2
 *
 *   count = 1, node1 = 10
 *   loop: count != 2  ->  node1 = 20, count = 2
 *   exit (count == K), node1 = 20, node1.prev = 10
 *
 *   node.prev = 10        node.next = 20
 *   10.next   = 99        20.prev   = 99
 *
 *   Result: 10 <-> 99 <-> 20 <-> 30
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES
 *
 *   head == null        -> return null, nothing to insert before
 *   K == 1              -> new head, handled by its own branch
 *   K == length + 1     -> loop exits with node1 == null, guard returns head
 *                          unchanged (this problem does not ask you to append)
 *   K > length + 1      -> same guard, provided the loop condition is correct
 *   K <= 0              -> not handled; treated as "not position 1", walks and
 *                          returns unchanged. Fine unless the spec says
 *                          otherwise.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 *   Time  : O(K), bounded by O(n)  — one walk, no rescanning
 *   Space : O(1)                   — pointers only, no extra structure
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — this attempt
 *
 *   Wrote:  while(node != null && count != K)
 *   Needed: while(node1 != null && count != K)
 *
 *   `node` is the newly created node. It is never null, so the null guard in
 *   the condition did nothing at all. The `if(node1 == null) return head;`
 *   below therefore only fired when K was exactly length+1, where the loop
 *   happened to exit on the count instead. For any larger K the loop kept
 *   running with node1 already null and `node1.next` threw an NPE.
 *
 *   1-node list, K = 3:
 *       count=1, node1=head
 *       iter 1: node1 = head.next = null, count = 2
 *       iter 2: condition still true (2 != 3) -> node1.next -> NPE
 *
 *   ROOT CAUSE, and it is not carelessness: the two pointers were named `node`
 *   and `node1`. One character apart, neither name says what it does, so the
 *   eye cannot catch the swap. Named properly the bug is visible on sight:
 *
 *       ListNode newNode = new ListNode(X);   // the thing being inserted
 *       ListNode curr    = head;              // the thing that walks
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG — 5th occurrence
 *
 *   The loop variable not doing what the condition claims it does.
 *     1. Graph colouring        — counter never incremented
 *     2. Sudoku digit loop      — counter never incremented
 *     3. Expression add ops     — counter never incremented
 *     4. insertAtKthPosition    — counter never incremented
 *     5. insertBeforeKthPosition— wrong variable in the condition  <- here
 *
 *   THE HABIT: after writing any while condition, read it aloud and name which
 *   variable moves inside the body.
 *       "While curr isn't null and count isn't K — curr moves, count moves." OK.
 *   If a variable appears in the condition but never changes in the body, it is
 *   either a bug or it does not belong there.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: no.
 *   The algorithm was right first time — the walk, the K==1 branch, the splice
 *   order, and the reasoning that node1.prev cannot be null. What failed was a
 *   name collision, not understanding. Fix the naming habit instead of
 *   re-solving the problem.
 *
 * ============================================================================
 */
lass Solution {
    public ListNode insertBeforeKthPosition(ListNode head, int X, int K) {
        if(head==null) return null;
        ListNode node=new ListNode(X);
        if(K==1) 
        {
            node.next=head;
            head=node;
            node.next.prev=node;
            return head;
        }
        int count=1;
        ListNode node1=head;

        while(node1!=null && count!=K)
        {
            node1=node1.next;
            count++;
        }
        if(node1==null) return head;
        node.prev=node1.prev;
        node.next=node1;
        node.prev.next=node;
        node.next.prev=node;
        return head;

    }
}