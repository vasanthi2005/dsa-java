/* ============================================================================
 * 328. ODD EVEN LINKED LIST                                         [Medium]
 * https://leetcode.com/problems/odd-even-linked-list/
 * ============================================================================
 *
 * PROBLEM
 *   Group all nodes at ODD positions together, followed by all nodes at EVEN
 *   positions. Positions are 1-based and refer to place in the list, NOT to the
 *   values stored. Relative order within each group must be preserved.
 *   O(1) extra space, O(n) time.
 *
 *       1 -> 2 -> 3 -> 4 -> 5   becomes   1 -> 3 -> 5 -> 2 -> 4
 *
 *   The values here happen to be 1..5, which makes it LOOK like the odd and
 *   even numbers are being separated. They are not. With input 7 -> 2 -> 9 the
 *   answer is 7 -> 9 -> 2. Position, not value. Same trap as insertBeforeX
 *   versus insertBeforeKthPosition — read which one the problem means.
 *
 * ----------------------------------------------------------------------------
 * THE IDEA — two chains woven through one list
 *
 *   You are not walking one list. You are UNWEAVING one list into two, then
 *   stitching them end to end.
 *
 *       original:  1 -> 2 -> 3 -> 4 -> 5
 *       odd chain: 1 -> 3 -> 5
 *       even chain:     2 -> 4
 *       joined:    1 -> 3 -> 5 -> 2 -> 4
 *
 *   Both chains are built SIMULTANEOUSLY in a single pass, which is what buys
 *   the O(1) space. No new nodes are allocated — the existing nodes are
 *   rewired in place.
 *
 *   Each chain needs its own walking pointer, because each is growing
 *   independently. Two chains, two hands.
 *
 * ----------------------------------------------------------------------------
 * THE BOOKMARK — and why the problem is unsolvable without it
 *
 *   When the loop finishes, the odd tail must point at the START of the even
 *   chain. But `even` has spent the whole loop walking to the END of the even
 *   chain, and by then it is null or on the last even node.
 *
 *   Trace it:  after the loop on 1..5,  odd -> 5,  even -> null
 *              odd chain is 1 -> 3 -> 5,  even chain is 2 -> 4
 *              and NOTHING anywhere points at node 2
 *
 *   The even chain still exists in memory, fully built, and is completely
 *   unreachable. The answer is sitting there and cannot be named.
 *
 *   So: save the even head BEFORE the loop, in a pointer that never moves
 *   again. That is exactly what `dummy` did when building the sum list in
 *   problem 2 — one finger parked deliberately so the start can be found after
 *   the other finger has wandered off.
 *
 *       THE GENERAL RULE: whenever a pointer must walk to the end of something
 *       you will later need the start of, bookmark the start before you move.
 *
 * ----------------------------------------------------------------------------
 * LINK, THEN WALK — the two-line unit
 *
 *   Per chain, per iteration:
 *
 *       odd.next = odd.next.next;   // LINK — dot on the left, structure changes
 *       odd = odd.next;             // WALK — finger moves, structure untouched
 *
 *   Get these the wrong way round, or write only the walk, and the pointers
 *   tour the list while changing nothing.
 *
 *       am I MOVING or am I BUILDING?
 *       building  ->  the left side has a dot in it
 *       moving    ->  it does not
 *
 *   Note the step size: `odd.next.next` reaches two nodes ahead, then the walk
 *   lands on it. That is ONE hop per chain per iteration — the chains advance
 *   by one of their own nodes, which is two of the original list's nodes. Do
 *   not then add a further `odd = odd.next`; that makes the step three.
 *
 * ----------------------------------------------------------------------------
 * THE LOOP CONDITION
 *
 *       while (even != null && even.next != null)
 *
 *   Why guard `even` and not `odd`: `even` starts one node ahead of `odd` and
 *   stays ahead for the entire traversal. Guard the leader and the follower is
 *   safe for free.
 *
 *   Why both clauses:
 *       even != null       there is still an even node to extend from
 *       even.next != null  there is still a node beyond it for `odd` to link to
 *
 *   Why one condition handles both list lengths:
 *       odd length  (1..5):  stops because even becomes null
 *       even length (1..6):  stops because even.next becomes null
 *   Each clause catches one case. That is why it is not two separate branches.
 *
 * ----------------------------------------------------------------------------
 * SHORT-CIRCUIT GUARDING — the rule, stated properly
 *
 *   A null check guards a dereference only when it short-circuits in the
 *   direction that SKIPS the dereference. Both operators can do this; they pair
 *   with opposite phrasings.
 *
 *       x == null || x.foo     x null -> left TRUE  -> || stops  -> SAFE
 *       x != null && x.foo     x null -> left FALSE -> && stops  -> SAFE
 *
 *       x == null && x.foo     x null -> left TRUE  -> evaluates x.foo -> NPE
 *       x != null || x.foo     x null -> left FALSE -> evaluates x.foo -> NPE
 *
 *       check phrased "== null"  ->  pair with ||   ("bail out if null or ...")
 *       check phrased "!= null"  ->  pair with &&   ("go on if not null and ...")
 *
 *   Both lines in this solution are guards, and they use DIFFERENT operators:
 *       if   (head == null || head.next == null)      <- == null, so ||
 *       while(even != null && even.next != null)      <- != null, so &&
 *   That is not inconsistency. It is the rule above, applied twice.
 *
 * ----------------------------------------------------------------------------
 * WALKTHROUGH      1 -> 2 -> 3 -> 4 -> 5   (odd length)
 *
 *   setup     odd=1  evenHead=2  even=2
 *
 *   iter 1    even=2, even.next=3, both non-null -> enter
 *             odd.next  = 1.next.next = 3     ->  1 -> 3
 *             even.next = 2.next.next = 4     ->  2 -> 4
 *             odd  = 3        even = 4
 *
 *   iter 2    even=4, even.next=5, both non-null -> enter
 *             odd.next  = 3.next.next = 5     ->  3 -> 5
 *             even.next = 4.next.next = null  ->  4 -> null
 *             odd  = 5        even = null
 *
 *   iter 3    even == null -> exit on the first clause
 *
 *   join      odd.next = evenHead             ->  5 -> 2
 *   return    head  ->  1 -> 3 -> 5 -> 2 -> 4            ✓
 *
 *   1 -> 2 -> 3 -> 4   (even length)
 *
 *   iter 1    odd 1->3,  even 2->4,  odd=3, even=4
 *   iter 2    even=4, even.next == null -> exit on the SECOND clause
 *   join      3 -> 2    ->   1 -> 3 -> 2 -> 4            ✓
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES
 *
 *   head == null        -> guard returns head (null)
 *   single node         -> guard returns head; no even chain exists
 *   two nodes           -> loop body never runs (even.next is null),
 *                          join is a no-op, list already correct
 *
 *   The guard exists so the setup line `head.next` cannot NPE. Without it,
 *   `evenHead = head.next` crashes on an empty list.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 *   Time  : O(n)  — one pass, each node visited once
 *   Space : O(1)  — three pointers, zero allocations, rewiring in place
 *
 *   The O(1) is the point of the problem. Collecting odd and even nodes into
 *   two ArrayLists and rebuilding would be O(n) space and would not count.
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — five attempts
 *
 *   ATTEMPT 1
 *     One pointer only; `node` never advanced; even nodes discarded entirely.
 *     Trace gave 1 -> 5 with three nodes orphaned. No return statement.
 *     -> The structural realisation needed was "two chains, not one walk."
 *
 *   ATTEMPT 2
 *     Two pointers identified — correct, and the hard part of the problem.
 *     But all four body lines were WALKS; nothing linked. The list came out
 *     unchanged. Step size was three, not one (two-hop jump plus an extra
 *     one-hop). Condition dereferenced `.next.next` unguarded.
 *
 *   ATTEMPT 3
 *     Body corrected to link-then-walk, written unaided. Correct from here on.
 *     Bookmark still absent. Condition still `||`.
 *
 *   ATTEMPT 4
 *     Bookmark added, join added, return added — all correct.
 *     Condition still `||` -> NPE when even becomes null.
 *
 *   ATTEMPT 5
 *     Changed the operator on the WRONG LINE: broke the `if` guard (which was
 *     correct) and left the `while` untouched.
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG — 7th occurrence
 *
 *   The loop variable that does not move, or moves wrongly.
 *     1. Graph colouring             counter never incremented
 *     2. Sudoku digit loop           counter never incremented
 *     3. Expression add operators    counter never incremented
 *     4. insertAtKthPosition         counter never incremented
 *     5. insertBeforeKthPosition     wrong variable in the condition
 *     6. reverseList                 prev never advanced, then to wrong node
 *     7. oddEvenList                 node never advanced (attempt 1), then
 *                                    moved without building (attempt 2)
 *
 *   SECOND PATTERN, now 3 occurrences in 4 days — moving versus building:
 *     prev = temp        instead of  prev = curr          (reverseList)
 *     curr = node        instead of  curr.next = node     (addTwoNumbers)
 *     all-walks body     instead of  link then walk       (oddEvenList)
 *   Same root: assigning TO a pointer when the intent was to assign THROUGH it.
 *
 *   THIRD PATTERN — editing the wrong line under fatigue:
 *     `node!!=null` (15 Dec), operator moved to the `if` instead of the `while`
 *     (17 Dec). Both after 45+ minutes on one problem. Not comprehension.
 *
 * ----------------------------------------------------------------------------
 * NAMING — the cause of at least two bugs this week
 *
 *   Used:      node1, node2, curr
 *   Should be: odd, even, evenHead
 *
 *   `curr` was the BOOKMARK — the one pointer that must never move — and the
 *   name says the opposite. `node1`/`node2` carry no meaning, so the eye cannot
 *   catch a swap between them. Name a pointer after its JOB and whole classes
 *   of bug become visible on sight rather than only in a debugger.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: YES.
 *   One hour, five attempts, on a Medium whose core insight (two chains) was
 *   reached in the first fifteen minutes. The gap was never the idea — it was
 *   assembling link-then-walk, the bookmark and the guard without prompting.
 *
 *   Redo in 4 days, from blank. Before writing, say out loud: how many
 *   pointers, what each one's job is, and which one never moves.
 *
 * ============================================================================
 */

class Solution {
    public ListNode oddEvenList(ListNode head) {
        if (head == null || head.next == null)
            return head;

        ListNode odd = head; // walks the odd chain
        ListNode evenHead = head.next; // BOOKMARK — never moves again
        ListNode even = evenHead; // walks the even chain

        while (even != null && even.next != null) {
            odd.next = odd.next.next; // link
            even.next = even.next.next; // link
            odd = odd.next; // walk
            even = even.next; // walk
        }

        odd.next = evenHead; // stitch the two chains together
        return head;
    }
}
