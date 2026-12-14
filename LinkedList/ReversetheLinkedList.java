/* ============================================================================
 * 206. REVERSE LINKED LIST                                            [Easy]
 * https://leetcode.com/problems/reverse-linked-list/
 * ============================================================================
 *
 * PROBLEM
 *   Given the head of a SINGLY linked list, turn every arrow around and return
 *   the new head. The old tail becomes the head; the old head becomes the tail.
 *
 * ----------------------------------------------------------------------------
 * THE FALSE START, AND WHY IT MATTERS
 *
 *   First instinct was: walk to the end, then come back using curr.prev.
 *
 *   There is no prev. This is a SINGLY linked list. That idea arrived because
 *   the previous hour was spent entirely in doubly linked lists, where walking
 *   backwards is free. Reaching the end of a singly linked list is a dead end.
 *
 *   Also worth separating: "printing in reverse" is not "reversing". The task
 *   is to physically rewire the arrows and return the new head, not to produce
 *   reversed output. A recursive print-on-the-way-back would look correct and
 *   change nothing.
 *
 *   TAKEAWAY: before choosing an approach, check which pointers the node
 *   actually has. Singly = next only. Doubly = next and prev. The data
 *   structure decides what is even possible.
 *
 * ----------------------------------------------------------------------------
 * THE REAL IDEA — three pointers, and why three
 *
 *   Stand on a node. You want its next to point BACKWARDS, at the node you just
 *   came from. But the instant you overwrite curr.next, your only route to the
 *   rest of the list is gone.
 *
 *   So at the moment of the flip you must be holding:
 *     prev  — the node you just finished flipping (what you point backwards at)
 *     curr  — the node you are flipping right now
 *     temp  — the node ahead, saved BEFORE the flip destroys the link to it
 *
 *   Three is the minimum. Two is not enough, and that is the whole insight.
 *
 * ----------------------------------------------------------------------------
 * THE LOOP BODY — order is the entire problem
 *
 *       temp = curr.next;    // 1. save the way forward
 *       curr.next = prev;    // 2. flip the arrow
 *       prev = curr;         // 3. prev catches up to where curr is
 *       curr = temp;         // 4. curr moves on
 *
 *   Line 1 must precede line 2, or the rest of the list is unreachable.
 *   Line 3 must precede line 4, or prev loses track of the node just flipped.
 *
 *   MENTAL MODEL: prev trails curr by exactly one node, the whole way down the
 *   list. They shuffle forward together, never jump to the same place.
 *
 * ----------------------------------------------------------------------------
 * THE THREE SETUP DECISIONS
 *
 *   prev = null
 *     The old head becomes the new TAIL, and a tail points at nothing. So the
 *     very first flip must write null into head.next. That only happens if prev
 *     starts as null.
 *
 *   while (curr != null)
 *     Every node needs flipping, including the last one. Condition on curr, not
 *     on curr.next — curr.next != null stops one node early and leaves the last
 *     arrow pointing the wrong way. It also NPEs on an empty list, because it
 *     dereferences curr before checking it.
 *
 *   return prev
 *     When the loop exits, curr is null (walked off the end) and prev is parked
 *     on the last node processed — the old tail, which is the new head.
 *     Returning curr returns null. Returning head returns the new tail.
 *
 * ----------------------------------------------------------------------------
 * WALKTHROUGH      1 -> 2 -> 3 -> null
 *
 *   start   prev=null  curr=1
 *   iter 1  temp=2     1.next=null      prev=1   curr=2      null<-1  2->3
 *   iter 2  temp=3     2.next=1         prev=2   curr=3      null<-1<-2  3
 *   iter 3  temp=null  3.next=2         prev=3   curr=null   null<-1<-2<-3
 *   exit    curr==null, return prev=3
 *
 *   Result: 3 -> 2 -> 1 -> null
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES — all handled with no special branches
 *
 *   empty list (head == null)  -> loop never runs, returns prev == null
 *   single node               -> one flip, head.next = null, returns head
 *
 *   No if-statements needed. That is a sign the setup values are right: when
 *   prev starts as null and the condition is on curr, the degenerate cases fall
 *   out of the general code for free.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 *   Time  : O(n)  — one pass, each node visited once
 *   Space : O(1)  — three pointers, nothing allocated
 *
 *   (A recursive version exists and is O(n) space from the call stack. Learn it
 *   later; the iterative version is what interviewers expect by default.)
 *
 * ----------------------------------------------------------------------------
 * WHY THIS PROBLEM IS LOAD-BEARING
 *
 *   It is the building block for palindrome linked list, reorder list, reverse
 *   nodes in k-group, and add two numbers II. Those problems assume you can
 *   reverse a sublist without thinking about it. Until this is automatic, those
 *   are all harder than they need to be.
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — three attempts
 *
 *   ATTEMPT 1 — four bugs
 *     prev = curr                  should be null. Made node 1 point at itself.
 *     prev never advanced          the missing line. prev frozen at its start
 *                                  value, so every flip wrote the same node.
 *     while (curr.next != null)    stops one node early; NPEs on empty list.
 *     return prev                  right variable, wrong value, because of
 *                                  bug 2.
 *     Trace result: 1 -> 1, self-loop, list destroyed.
 *
 *   ATTEMPT 2 — one bug
 *     prev = temp                  should be prev = curr. prev and curr both
 *                                  jumped to temp, so they became the same node
 *                                  and curr.next = prev pointed a node at
 *                                  itself from iteration 2 onward.
 *     Trace result: returns null.
 *
 *   ATTEMPT 3 — correct.
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG — 6th occurrence
 *
 *   The loop variable that does not move, or moves to the wrong thing.
 *     1. Graph colouring             counter never incremented
 *     2. Sudoku digit loop           counter never incremented
 *     3. Expression add operators    counter never incremented
 *     4. insertAtKthPosition         counter never incremented
 *     5. insertBeforeKthPosition     wrong variable in the condition
 *     6. reverseList                 prev never advanced, then advanced to the
 *                                    wrong node                        <- here
 *
 *   THE FIVE-SECOND CHECK, which would have caught attempts 1 and 2:
 *     Read the loop body aloud, naming what changes.
 *       "temp moves, curr.next changes, prev moves, curr moves."
 *     Then ask of each variable: does it end up holding what its NAME claims?
 *       prev = "the node I just flipped"  ->  that is curr, not temp.
 *
 *   This is the sixth instance in roughly five weeks. The concept is not the
 *   problem — the algorithm was correct in the head before the first line was
 *   written, both times. The gap is between knowing the shape and executing it
 *   without a verification pass. That is the gap named on 11 Nov.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: YES.
 *   Not because the idea was wrong — it was right from the moment three
 *   pointers were identified. But three attempts on an Easy, with the pointer
 *   shuffle wrong in two different ways, means the four-line body is not yet
 *   automatic. It needs to be, because four harder problems are built directly
 *   on it.
 *
 *   Redo in 3 days. From blank. Write the four lines before anything else and
 *   check them against the names before writing the setup.
 *
 * ============================================================================
 */
public class ReversetheLinkedList {
    public ListNode reverseList(ListNode head) {
        ListNode curr = head;
        ListNode prev = null;
        ListNode temp = null;
        while (curr != null) {
            temp = curr.next;
            curr.next = prev;
            prev = curr;
            curr = temp;
        }
        return prev;
    }
}
