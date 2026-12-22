/* ============================================================================
 * 2. ADD TWO NUMBERS                                                [Medium]
 * https://leetcode.com/problems/add-two-numbers/
 * ============================================================================
 *
 * PROBLEM
 *   Two non-empty linked lists represent two non-negative integers, with the
 *   digits stored in REVERSE order, one digit per node. Add them and return the
 *   sum as a linked list in the same reverse order.
 *
 *       l1 = [2,4,3]   ->  342
 *       l2 = [5,6,4]   ->  465
 *       sum            ->  807   ->   [7,0,8]
 *
 * ----------------------------------------------------------------------------
 * READ THE SIGNATURE FIRST
 *
 *       public ListNode addTwoNumbers(ListNode l1, ListNode l2)
 *
 *   There is no parameter called `head`. "head" is not a keyword — it is just
 *   the name people give the first node. Here there are two lists, so the
 *   parameters are named after the lists. `l1` IS a head. `l2` IS a head.
 *
 *   And the RETURN TYPE is ListNode, which tells you the rest: nobody hands you
 *   the answer list. You build a third list and return its head.
 *
 *       three lists in play:  two to read, one to write.
 *
 * ----------------------------------------------------------------------------
 * WHY REVERSE ORDER IS A GIFT, NOT AN OBSTACLE
 *
 *   On paper you add from the RIGHT — the least significant digit first,
 *   carrying leftwards. In these lists the least significant digit is at the
 *   HEAD, which is the only end you can reach in a singly linked list.
 *
 *   So the storage order already matches the direction addition travels. Walk
 *   both lists forward from the head and you are doing exactly what you do on
 *   paper, in exactly the right order. No reversing needed.
 *
 *   (If the digits were stored forwards, this becomes a genuinely harder
 *   problem — that is LeetCode 445, and it needs stacks or a reversal.)
 *
 * ----------------------------------------------------------------------------
 * A NODE IS A BOX, A VARIABLE IS A FINGER
 *
 *   This is the concept the whole problem rests on, and it was the thing that
 *   had to be unpacked mid-attempt.
 *
 *            box                           finger
 *       +-----+---+                   curr
 *       |  7  | --+-->                  |
 *       +-----+---+                     v
 *        value  arrow              points at a box
 *       .val    .next              holds no value, has no arrow
 *
 *   A box lives in memory. A finger is yours to move around and is not a box.
 *
 *   TWO KINDS OF LINE, AND THE DOT IS THE TELL:
 *
 *       curr = node;          MOVE   — relabel my own hand, boxes unchanged
 *       curr = curr.next;     MOVE   — hand follows an existing arrow
 *
 *       curr.next = node;     BUILD  — reach through the finger, redraw an
 *                                      arrow, the structure actually changes
 *       curr.val  = 5;        BUILD  — change what is inside a box
 *
 *   `curr = node` connects NOTHING. The new box floats unreachable, nothing
 *   points at it, and dummy.next stays null. A chain only grows when something
 *   ALREADY IN the chain points at the newcomer.
 *
 *       ask before every pointer line: am I moving, or am I building?
 *       building -> the left side must contain a dot.
 *
 * ----------------------------------------------------------------------------
 * THE DUMMY NODE — what it is for
 *
 *   You are building a chain that does not exist yet. You make the first box.
 *   Where do you attach it? There is nothing to attach it to. So without a
 *   dummy, every build loop needs:
 *
 *       if (this is the first box)  head = node;
 *       else                        curr.next = node;
 *
 *   An `if` that is true exactly once, forever, in every list-building loop you
 *   will ever write. That is the head special case — the thing that caused five
 *   separate bugs in one week in December.
 *
 *   THE TRICK: before the loop, put down ONE FAKE BOX. Its value is garbage and
 *   must stay garbage. Point `curr` at it.
 *
 *       dummy          dummy              dummy
 *       curr             |       curr       |            curr
 *         v              v         v        v              v
 *     +---+----+     +---+---+ +---+----+ +---+---+   +---+----+
 *     | ? | nul|     | ? | --+>| 7 | nul| | ? | --+>..| 8 | nul|
 *     +---+----+     +---+---+ +---+----+ +---+---+   +---+----+
 *      before          after one digit        after three digits
 *
 *   Now there is ALWAYS a box to attach to. The question "is this the first
 *   one?" never arises.
 *
 *   TWO FINGERS, TWO JOBS:
 *       dummy  stays put forever  -> so the start can be found at the end
 *       curr   walks and builds   -> so there is always somewhere to attach
 *
 *   AND THAT IS WHY YOU RETURN dummy.next, NOT dummy:
 *       the real answer begins at the box AFTER the fake one.
 *       returning dummy hands back the garbage box.
 *
 *   Same idea as `evenHead` in problem 328: one deliberately parked finger.
 *
 * ----------------------------------------------------------------------------
 * THE CARRY IS A THIRD INPUT STREAM
 *
 *   This is the insight that makes the ugly end-cases disappear.
 *
 *   The obvious loop is `while (l1 != null && l2 != null)`, and it is wrong
 *   three ways:
 *       [9,9] + [1]  stops after one digit, abandoning l1's second 9
 *       [5]   + [5]  stops with carry=1 unspent, losing the leading 1
 *       any input    needs a trailing if-block to flush the carry
 *
 *   Instead, treat the carry as a list that might still have something in it:
 *
 *       while (l1 != null || l2 != null || carry != 0)
 *
 *       ||  because any ONE of the three still having something is a reason to
 *           keep going
 *       carry != 0  because a leftover carry is itself unfinished business
 *
 *   With the carry in the condition, [5]+[5] runs a SECOND iteration driven by
 *   nothing but the carry, and that iteration emits the leading 1. No trailing
 *   if-block. The end case handles itself.
 *
 * ----------------------------------------------------------------------------
 * PADDING A FINISHED LIST WITH ZEROS
 *
 *       int a = (l1 != null) ? l1.val : 0;
 *       int b = (l2 != null) ? l2.val : 0;
 *
 *   A list that has run out contributes 0 — exactly what you do on paper when
 *   adding 99 + 1, padding the shorter number with zeros.
 *
 *   The `? :` is a compact if-else that PRODUCES A VALUE:
 *       (condition) ? valueIfTrue : valueIfFalse
 *   reads as "if l1 isn't null use l1.val, otherwise use 0".
 *
 *   And advance only what still exists:
 *       if (l1 != null) l1 = l1.next;
 *   Without the guard, l1.next on a null l1 is an NPE.
 *
 * ----------------------------------------------------------------------------
 * SPLITTING A SUM INTO DIGIT AND CARRY
 *
 *       sum = 13
 *       sum % 10  =  3   the digit that STAYS in this position
 *       sum / 10  =  1   the part that CARRIES to the next position
 *
 *   Because each node holds a single digit 0-9 and there are at most two of
 *   them plus a carry, sum maxes out at 9 + 9 + 1 = 19. So the carry is only
 *   ever 0 or 1, and sum % 10 is always a single digit. No loop needed to
 *   normalise.
 *
 *   Attempt 1 computed sum / 10 and never computed sum % 10 — the carry was
 *   extracted and the digit thrown away.
 *
 * ----------------------------------------------------------------------------
 * WALKTHROUGH      l1 = [9,9]  (= 99),   l2 = [1]  (= 1),   expect [0,0,1]
 *
 *   setup   dummy=? curr=dummy carry=0
 *
 *   iter 1  l1=9 l2=1 carry=0   -> a=9 b=1 sum=10
 *           carry=1  digit=0    -> append 0
 *           l1 -> 9 (second)    l2 -> null
 *
 *   iter 2  l1=9 l2=null carry=1 -> a=9 b=0 sum=10
 *           carry=1  digit=0     -> append 0
 *           l1 -> null           l2 stays null
 *
 *   iter 3  l1=null l2=null carry=1 -> a=0 b=0 sum=1
 *           carry=0  digit=1        -> append 1
 *
 *   iter 4  l1 null, l2 null, carry 0 -> all three clauses false, exit
 *
 *   return dummy.next -> [0,0,1] = 100 = 99 + 1                     ✓
 *
 *   Note iterations 2 and 3: iteration 2 ran because l1 still had a digit,
 *   iteration 3 ran because of the carry alone. Three different clauses did
 *   the work on three different passes.
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES — all absorbed by the condition, no special branches
 *
 *   different lengths        -> the ternary pads the shorter list with 0
 *   carry past both lists    -> carry != 0 drives one extra iteration
 *   [0] + [0]                -> one iteration, sum 0, returns [0]
 *   maximum per position     -> 9 + 9 + 1 = 19, carry never exceeds 1
 *
 *   If you find yourself writing `if (carry > 0)` after the loop, the loop
 *   condition is doing too little.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 *   Time  : O(max(m, n))  — one pass, plus at most one extra node for a
 *                           trailing carry
 *   Space : O(max(m, n))  for the output list, which the problem requires.
 *           O(1) auxiliary — three pointers and two ints.
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — four attempts plus a concept stop
 *
 *   ATTEMPT 1  (partial)
 *     carry = sum / 10 computed; sum % 10 never computed — digit discarded.
 *     No walking pointer at all; dummy declared but nothing to build with.
 *     Wrote l1.data — LeetCode's ListNode uses .val. GFG uses .data; the habit
 *     carried over. Check the field name every time the platform changes.
 *
 *   ATTEMPT 2
 *     curr.val = digit;  curr = curr.next;
 *     Wrote INTO the dummy — the one box whose value must stay garbage — then
 *     curr = curr.next set curr to null, so iteration 2 NPEs on curr.val.
 *     Root cause: tried to fill boxes that do not exist yet. Each digit needs a
 *     NEW box created and attached.
 *
 *   ATTEMPT 3
 *     ListNode node = new ListNode(digit);   curr = node;
 *     Box created correctly, then never linked. `curr = node` moved the hand
 *     instead of building. Nothing pointed at the new box; dummy.next stayed
 *     null; the method returned null.
 *     -> THIS is where the box/finger model had to be unpacked from scratch.
 *        Said plainly: "i didnt understand the whole concept of dummy or this."
 *        Correct call. Should have come two attempts earlier.
 *
 *   ATTEMPT 4
 *     curr.next = node; curr = curr.next;  — build loop correct, written
 *     unaided after the concept landed. Still had && in the condition, so
 *     [9,9]+[1] and [5]+[5] both failed.
 *
 *   FINAL
 *     The || condition, the carry clause and the ternary padding were given
 *     rather than derived. That is the part to re-derive on the redo.
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG
 *
 *   Moving versus building — occurrence 2 of 3 that week:
 *     prev = temp     instead of  prev = curr          (reverseList, 14 Dec)
 *     curr = node     instead of  curr.next = node     (this one,    15 Dec)
 *     all-walks body  instead of  link then walk       (oddEvenList, 17 Dec)
 *
 *   Guard-first short-circuit — the condition dereferenced a possibly-null
 *   pointer, same family as the && / || confusion on 17 Dec.
 *
 *   Platform field names — .data (GFG) versus .val (LeetCode). First
 *   occurrence; worth watching.
 *
 * ----------------------------------------------------------------------------
 * WHAT WENT RIGHT, AND IT MATTERS
 *
 *   The dummy node was reached for UNPROMPTED at the very first attempt, one
 *   week after it was recommended as the fix for the recurring head special
 *   case. The reason for it was not yet understood — but the instinct to use it
 *   arrived first, which is usually the order these things come in.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: YES.
 *   The box/finger model needed explaining from scratch mid-problem, and the
 *   final loop condition was handed over rather than worked out. Neither is a
 *   failure — but neither is retained yet either.
 *
 *   Redo in 4 days, from blank. The test: write the four-line build body and
 *   the three-clause condition with no reference, and be able to say in one
 *   sentence why the return is dummy.next.
 *
 * ============================================================================
 */

class Solution {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode();   // fake first box — value never used
        ListNode curr  = dummy;            // walks and builds
        int carry = 0;

        while (l1 != null || l2 != null || carry != 0) {
            int a = (l1 != null) ? l1.val : 0;   // a finished list contributes 0
            int b = (l2 != null) ? l2.val : 0;
            int sum = a + b + carry;

            carry = sum / 10;                    // what moves to the next place
            curr.next = new ListNode(sum % 10);  // BUILD — what stays here
            curr = curr.next;                    // WALK

            if (l1 != null) l1 = l1.next;        // advance only what exists
            if (l2 != null) l2 = l2.next;
        }

        return dummy.next;                 // skip the garbage box
    }
}