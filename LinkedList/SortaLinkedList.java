/* ============================================================================
 * SORT A LINKED LIST OF 0s, 1s AND 2s                                 [Medium]
 * (GFG 778 — also known as "segregate 0s, 1s and 2s")
 * ============================================================================
 *
 * PROBLEM
 *   A singly linked list whose nodes hold only 0, 1 or 2. Sort it and return
 *   the head. Must be done IN PLACE by changing links — not by creating new
 *   nodes.
 *
 *       [1, 0, 2, 0, 1]  ->  [0, 0, 1, 1, 2]
 *
 * ----------------------------------------------------------------------------
 * THE IDEA — three chains, unwoven in one pass, then stitched
 *
 *   This is problem 328 (oddEvenList) with three groups instead of two.
 *   Walk the original list once. Every node goes onto one of three chains
 *   depending on its value. Then join the chains end to end.
 *
 *       original:   1 -> 0 -> 2 -> 0 -> 1
 *       zeros:      0 -> 0
 *       ones:       1 -> 1
 *       twos:       2
 *       joined:     0 -> 0 -> 1 -> 1 -> 2
 *
 *   No node is created and no value is copied — the same five nodes come out,
 *   wearing different arrows.
 *
 * ----------------------------------------------------------------------------
 * WHY SIX POINTERS, NOT THREE
 *
 *   Three chains, and each chain needs TWO pointers:
 *       an ANCHOR that never moves   -> so the chain's start can be found later
 *       a WALKER that builds         -> so there is always somewhere to attach
 *
 *   Plus `curr`, which walks the ORIGINAL list. You read with one hand and
 *   write with three.
 *
 *   NOTE WHY ALL THREE NEED AN ANCHOR, WHERE oddEvenList NEEDED ONLY ONE:
 *   there, the odd chain started at `head`, which you already had. Here you do
 *   not know whether the first node is a 0, a 1 or a 2, so no chain has a known
 *   first node. Every chain gets a placeholder.
 *
 * ----------------------------------------------------------------------------
 * THE ANCHOR'S VALUE IS MEANINGLESS — AND MUST STAY THAT WAY
 *
 *   Asked during this attempt: "but we are putting a zero already as data?"
 *   Correct instinct, and the answer matters.
 *
 *   The anchor's value is never read, because the method returns zeroD.NEXT —
 *   the first real node. The anchor is skipped, nothing points at it, and it is
 *   discarded. `new ListNode()` works just as well where the class offers a
 *   no-argument constructor.
 *
 *   Then asked: "why add data at all, we can just use dummy right?" — yes, and
 *   that is the cleaner form. But note the trap that followed: the first draft
 *   compared `curr.data == zeroD.data`, which WORKS but makes the algorithm
 *   depend on the filler values it had just been established were meaningless.
 *   Compare against the literal instead:  curr.data == 0.
 *
 *   PLATFORM NOTE: LeetCode's ListNode offers ListNode(), ListNode(int),
 *   ListNode(int, ListNode). GFG's Node often offers only Node(int data) — no
 *   no-arg constructor, so a value must be passed and ignored. Check the
 *   boilerplate above the method. (Same family as .data vs .val.)
 *
 * ----------------------------------------------------------------------------
 * THE LOOP BODY — link, then walk
 *
 *       zero.next = curr;        // LINK  — dot on the left, structure changes
 *       zero = zero.next;        // WALK  — finger moves
 *
 *   Three branches, same two lines each, different chain. `curr = curr.next`
 *   goes ONCE at the bottom, not inside every branch.
 *
 *   WHY WALKING THE ORIGINAL LIST STILL WORKS WHILE YOU REWIRE IT: every write
 *   targets the tail of a chain — a node already passed. `curr.next` is read
 *   before anything can overwrite it, so the traversal is never corrupted. That
 *   is not luck; it is why the pattern is safe.
 *
 * ----------------------------------------------------------------------------
 * THE JOINS — ORDER MATTERS, AND THIS IS THE REAL TRAP
 *
 *       one.next  = twoD.next;   // 1. close the ones chain onto the twos
 *       zero.next = oneD.next;   // 2. then hook that whole run onto the zeros
 *       two.next  = null;        // 3. end the list
 *
 *   JOIN FROM THE BACK FORWARDS. Each join READS the head of the chain to its
 *   right, so that chain must be finished before it is read.
 *
 *   Get it the wrong way round and an empty middle chain loses everything after
 *   it. Trace [0, 2, 0] — no 1s:
 *
 *       wrong order:
 *         zero.next = oneD.next   -> oneD.next is still null -> C.next = null
 *         one.next  = twoD.next   -> oneD.next = B, but nothing points at oneD
 *         result: [0, 0]  — the 2 is stranded in memory, unreachable
 *
 *       right order:
 *         one.next  = twoD.next   -> one IS oneD, so oneD.next = B
 *         zero.next = oneD.next   -> oneD.next is now B, so C.next = B
 *         result: [0, 0, 2]                                            ✓
 *
 *   WHY THE RIGHT ORDER HANDLES AN EMPTY CHAIN FOR FREE — this is the whole
 *   trick: when a chain is empty its WALKER IS ITS ANCHOR. So writing to
 *   `one.next` and reading `oneD.next` touch the same memory, and the twos pass
 *   straight through to the zeros with no if-statement anywhere.
 *
 * ----------------------------------------------------------------------------
 * two.next = null — THE LINE THAT TURNS A WRONG ANSWER INTO A HANG
 *
 *   Take [1,0,2,0,1], nodes named by position:
 *
 *       A(1) -> B(0) -> C(2) -> D(0) -> E(1) -> null
 *
 *   Every arrow, before and after:
 *
 *       node  start      rewritten by                      end
 *       A     -> B       the loop, when E joins the ones   -> E
 *       B     -> C       the loop, when D joins the zeros  -> D
 *       C     -> D       NOBODY                            -> D, still
 *       D     -> E       join 2 (zero.next = oneD.next)    -> A
 *       E     -> null    join 1 (one.next = twoD.next)     -> C
 *
 *   C is the tail of the twos chain. There is no join after it, because the
 *   twos are last — so C keeps its ORIGINAL arrow, which pointed at D. And D is
 *   now sitting in the zeros chain.
 *
 *   Walk the result:  B -> D -> A -> E -> C -> D -> A -> E -> C -> ...
 *                              ^______________|
 *
 *   A CYCLE. Note also what happened to the only null in the list: E was the
 *   last node, and join 1 overwrote E.next with C. The one ending was consumed
 *   in the middle and never replaced.
 *
 *   The judge prints with `while (node != null)`, which now never terminates —
 *   so the verdict is Time Limit Exceeded or a hang, NOT "expected X got Y".
 *   That is strictly worse, because the error message says nothing.
 *
 *   GENERAL RULE: when a list is rebuilt by moving nodes between chains, every
 *   node's outgoing arrow is rewritten EXCEPT the final one. The last node
 *   keeps a stale arrow pointing backwards into the list just rebuilt.
 *   Terminating it is always the last line.
 *
 * ----------------------------------------------------------------------------
 * DOES THIS BREAK "WITHOUT CREATING NEW NODES"?
 *
 *   Three anchor nodes are allocated. Strictly, that is three new nodes — but:
 *     - it is O(1), a fixed three regardless of list length
 *     - they are discarded; the RETURNED list is made entirely of the original
 *       nodes, which is what the constraint is actually about
 *   Every standard solution does this. A dummy-free version is possible —
 *   track a head and a tail per chain with null checks — but it reintroduces
 *   the "is this the first node?" special case three times over.
 *
 *   AND THE OTHER APPROACH, asked about at the start: count the 0s, 1s and 2s,
 *   then walk back through overwriting the values. O(n) time, O(1) space, two
 *   passes, much shorter. The problem rules it out explicitly — "by changing
 *   the links between the nodes" — because it changes DATA, not LINKS. In a
 *   real system the nodes might carry other fields alongside the digit, and
 *   overwriting values would scramble them. Worth knowing both; write the one
 *   the constraint asks for.
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES — all absorbed, no guard needed
 *
 *   empty list   -> loop never runs; all walkers sit on their anchors;
 *                   both joins read null; returns zeroD.next == null
 *   one node     -> joins its chain, passes through, returned
 *   no 1s        -> handled by the join order (above)
 *   no 0s        -> zeroD.next is the ones chain; still correct
 *   all one value-> two empty chains, both passed through
 *
 *   A guard clause here is OPTIONAL, and an optional guard is a guard that can
 *   be wrong — this attempt's was. If written at all:
 *       if (head == null || head.next == null) return head;
 *   `== null` pairs with `||`. Returns HEAD, not null: a one-node list is
 *   already sorted.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 *   Time  : O(n)  — one pass, each node visited once; joins are O(1)
 *   Space : O(1)  — six pointers and three discarded anchors
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — five attempts
 *
 *   START: could not begin. Concept was correct and arrived fast (three chains
 *     plus bookmarks, derived from oddEvenList in two messages) but translating
 *     plan into line one stalled. Resolved with a skeleton; the loop was then
 *     written correctly FIRST TIME — a real improvement on oddEvenList five
 *     days earlier, where the loop took three attempts.
 *
 *   ATTEMPT 2 — loop correct. Three faults after it:
 *     zero.next = oneD        attached the ANCHOR, leaking the filler node into
 *                             the output: [1,0,2] came out [0,1,1,2,2].
 *                             Should be oneD.next.
 *                             (The suspicion raised earlier — "we are putting a
 *                             zero already as data" — was CORRECT. This is
 *                             exactly how it leaks. Right instinct, wrong line.)
 *     two.next missing        -> cycle, as traced above
 *     curr.data == zeroD.data fragile; depends on filler values
 *
 *   ATTEMPT 3 — fixed all three, then:
 *     else if (curr.data == 0)   should be == 1. Both branches tested 0, so the
 *                                ones branch was unreachable and every 1 fell
 *                                through to the else. [1,0,2] -> [0].
 *
 *   ATTEMPT 4 — fixed ==1 and swapped the joins into the right order. Then
 *     added an unrequested guard with two faults in one line:
 *       if (head == null || head.next != null) return null;
 *       -> != should be ==   (any list of 2+ nodes returned null immediately)
 *       -> return head, not null
 *     The OPERATOR PAIRING was right, which was the 17 Dec failure. Progress.
 *
 *   ATTEMPT 5 — correct.
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG
 *
 *   MOVING vs BUILDING — not a fault this time. zero.next = curr followed by
 *   zero = zero.next was correct in all three branches, unaided, first try.
 *   Three occurrences in four days last week; zero this week. Consider it
 *   learned.
 *
 *   WRONG LINE / WRONG CONSTANT UNDER FATIGUE — 4th occurrence:
 *     node!!=null (15 Dec) · operator edited into the if instead of the while
 *     (17 Dec) · == 0 duplicated into both branches · head.next != null
 *   All four late in a long session. Not comprehension. The fix is a break, not
 *   more explanation.
 *
 *   GUARD CLAUSES — writing one that was not needed, and getting it wrong.
 *   Ask first whether the algorithm already absorbs the case.
 *
 * ----------------------------------------------------------------------------
 * FOR notes.md — three rules, all bigger than this problem
 *
 *   1. BOOKMARK RULE (3rd appearance: addTwoNumbers, oddEvenList, here)
 *      When a pointer must walk to the end of something whose START will be
 *      needed later, save the start before moving.
 *
 *   2. TERMINATE THE TAIL (new)
 *      Rebuilding a list by moving nodes leaves exactly one stale arrow — the
 *      final node's. It points backwards into the rebuilt list. Set it to null.
 *
 *   3. JOIN FROM THE BACK FORWARDS (new)
 *      When stitching chains, each join reads the next chain's head, so finish
 *      right-hand chains first. An empty chain then passes through for free,
 *      because its walker and its anchor are the same node.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: YES — but for the joins only.
 *   The decomposition was fast and correct and the loop was clean first time.
 *   Everything that failed sat after the loop: anchor-vs-anchor.next, the join
 *   order, the termination. Those three lines are the problem.
 *
 *   Redo in 4 days, from blank. Pass the test only if [0,2,0] works on the
 *   first run.
 *
 * ============================================================================
 */
public class SortaLinkedList {
    public ListNode sortList(ListNode head) {
        ListNode zeroD = new ListNode(0); // anchors — values never read
        ListNode oneD = new ListNode(0);
        ListNode twoD = new ListNode(0);

        ListNode zero = zeroD; // walkers
        ListNode one = oneD;
        ListNode two = twoD;

        ListNode curr = head; // walks the original list
        while (curr != null) {
            if (curr.data == 0) {
                zero.next = curr; // link
                zero = zero.next; // walk
            } else if (curr.data == 1) {
                one.next = curr;
                one = one.next;
            } else {
                two.next = curr;
                two = two.next;
            }
            curr = curr.next; // advance once, at the bottom
        }

        one.next = twoD.next; // join back to front
        zero.next = oneD.next;
        two.next = null; // terminate — or the list cycles

        return zeroD.next; // skip the anchor
    }
}
