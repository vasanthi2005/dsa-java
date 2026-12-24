public class RemoveNthNodefromend {

}
/*
 * ============================================================================
 * 19. REMOVE NTH NODE FROM END OF LIST [Medium]
 * https://leetcode.com/problems/remove-nth-node-from-end-of-list/
 * ============================================================================
 *
 * PROBLEM
 * Given the head of a singly linked list and an integer n, remove the nth
 * node from the END of the list and return the head.
 *
 * [1,2,3,4,5], n = 2 -> [1,2,3,5] (node 4 removed)
 * [1], n = 1 -> []
 * [1,2], n = 1 -> [1]
 *
 * Follow-up, and the reason the problem exists: do it in ONE pass.
 *
 * ----------------------------------------------------------------------------
 * WHY THIS IS HARD AT ALL
 *
 * You can only walk forwards, and you do not know the length. So you cannot
 * count to the nth-from-the-end — there is nothing to count from.
 *
 * The two-pass solution is trivial and perfectly correct: walk once to get
 * the length L, walk again to node L-n, rewire. If an interviewer has not
 * asked for one pass, that answer is fine and is easier to get right.
 *
 * The one-pass solution is the gap trick below.
 *
 * ----------------------------------------------------------------------------
 * THE IDEA — two fingers held a fixed distance apart
 *
 * Put two pointers on the list, a fixed distance apart. Slide BOTH along
 * together. When the front one reaches the end, the back one is automatically
 * that same distance from the end — and the length was never needed.
 *
 * Like holding a ruler against a rope. You do not measure the rope. You slide
 * the ruler until it hits the end.
 *
 * [1,2,3,4,5], n = 2. Target: delete node 4, so `slow` must land on node 3.
 *
 * start, both on node 1 1 → 2 → 3 → 4 → 5 → null
 * ↑
 * s,f
 *
 * PHASE 1: move only fast, 2 1 → 2 → 3 → 4 → 5 → null
 * steps. The gap opens. ↑ ↑
 * s f
 *
 * PHASE 2: slide both, one 1 → 2 → 3 → 4 → 5 → null
 * each, until fast is on ↑ ↑
 * the LAST node. s f
 *
 * 1 → 2 → 3 → 4 → 5 → null
 * ↑ ↑
 * s f ← stop
 *
 * slow is on node 3. Delete slow.next.
 *
 * ----------------------------------------------------------------------------
 * THE INSIGHT, STATED PLAINLY
 *
 * TWO LOOPS WITH DIFFERENT EXIT CONDITIONS.
 *
 * Phase 1 COUNTS -> this is what opens the gap. Only fast moves.
 * Phase 2 DOES NOT -> it stops because the LIST ran out.
 *
 * Phase 2's exit condition being about the list, not a number, is precisely
 * what converts "n from the start" into "n from the end." That one sentence
 * is the problem.
 *
 * And phase 1 must move ONLY fast. Moving both from the first step is the
 * failure mode below: the gap never opens, so slow finishes n steps from the
 * START, which is a different node entirely.
 *
 * ----------------------------------------------------------------------------
 * THE TWO VALID PAIRINGS — pick one, do not mix
 *
 * phase 1 steps phase 2 exit slow lands on
 * ------------- ----------------- -------------
 * n while (fast.next != null) predecessor ✓
 * n + 1 while (fast != null) predecessor ✓
 *
 * Mixing them puts you off by one. Both are correct; the n-step version pairs
 * with the deeper null check, the n+1 version with the shallower one.
 *
 * ----------------------------------------------------------------------------
 * THE CASE THAT BREAKS IT: DELETING THE HEAD
 *
 * [1,2,3], n = 3. Phase 1 walks fast three steps: node1 → node2 → node3 →
 * null. Phase 2 then asks fast.next and throws.
 *
 * And even without the crash: removing a node means rewiring the node BEFORE
 * it, and nothing comes before the head.
 *
 * FIX A — one line after phase 1:
 *
 * if (fast == null) return head.next;
 *
 * If fast fell off during phase 1, n equals the length, so the node to delete
 * is the head, and the answer is everything after it.
 *
 * FIX B — a real dummy node, which removes the case instead of handling it:
 *
 * ListNode dummy = new ListNode(0);
 * dummy.next = head;
 * slow = dummy; fast = dummy; // start BOTH at the dummy
 * // then n+1 steps, phase 2 on (fast != null), return dummy.next;
 *
 * With a node sitting in front of the head, EVERY node has a predecessor —
 * including the head. No special case anywhere.
 *
 * ** THIS IS THE TEXTBOOK USE OF A DUMMY NODE. ** Every previous dummy this
 * month (addTwoNumbers, sortList) was for BUILDING a list — somewhere to
 * attach the first node. This one is for DELETING from a list — giving the
 * head a predecessor. Same node, two different jobs. Worth separating in
 * notes.md, because they look identical in code and solve opposite problems.
 *
 * ----------------------------------------------------------------------------
 * DO NOT DETACH THE REMOVED NODE
 *
 * slow.next = slow.next.next is the entire deletion. Nothing points at the
 * orphaned node any more and the garbage collector takes it.
 *
 * Adding slow.next.next = null afterwards does NOT tidy up — it points at the
 * wrong node. After the rewire, slow.next is the node AFTER the deleted one,
 * so setting its next to null truncates everything beyond. See the bug log.
 *
 * ----------------------------------------------------------------------------
 * WALKTHROUGH [1,2,3,4,5], n = 1 (n-step pairing)
 *
 * phase 1 fast moves 1 -> fast = node2, slow = node1
 * fast null check -> not null, carry on
 * phase 2 fast=node3 slow=node2
 * fast=node4 slow=node3
 * fast=node5 slow=node4
 * fast.next == null -> stop
 * rewire slow.next = slow.next.next -> node4.next = null
 * return [1,2,3,4] ✓
 *
 * [1,2], n = 2 (deleting the head)
 *
 * phase 1 fast moves 2 -> node1 → node2 → null
 * fast null check -> fast IS null, return head.next = node2
 * return [2] ✓
 *
 * ----------------------------------------------------------------------------
 * EDGE CASES
 *
 * n == length -> head is deleted; the fast == null check handles it
 * single node, n=1 -> phase 1 walks fast off the end; returns head.next,
 * which is null. Correct: the list becomes empty.
 * n == 1 -> deleting the tail; slow lands on the second-to-last
 *
 * NOTE: the constraints guarantee 1 <= n <= length, so n is never larger than
 * the list and head is never null. No guard clause is needed, and an
 * unnecessary guard is one that can be wrong — see the bug log, twice.
 *
 * ----------------------------------------------------------------------------
 * COMPLEXITY
 *
 * Time : O(n) — one pass. Phase 1 plus phase 2 together touch each node once
 * Space : O(1) — two pointers (three with a dummy)
 *
 * ----------------------------------------------------------------------------
 * BUG LOG — two attempts, and the same root cause in both
 *
 * ATTEMPT 1
 * if (head == null && head.next == null) -> && with == null. If head is
 * null the left side is TRUE and Java evaluates head.next -> NPE.
 * == null pairs with ||. FOURTH occurrence of this exact pairing.
 *
 * ListNode dummy = head.next; ListNode node = head;
 * while (count != n) { dummy = dummy.next; node = node.next; count++; }
 * -> BOTH pointers moved from step one, so the gap stayed at 1 forever.
 * A gap of 1 plus one step each is still a gap of 1. n therefore
 * controlled how FAR DOWN both went, not how far APART they were.
 * Deleted the node at index n+1 from the START.
 *
 * Why it looked right: that is the correct node exactly when the list
 * length equals 2n+1. [1,2,3,4,5] with n=2 passes. [1,2,3,4,5] with
 * n=1 gives [1,2,4,5]. A coincidence, not a solution.
 *
 * Naming: called the leading walker `dummy`. A dummy is an anchor that
 * never moves — this one walked. fast/slow or lead/trail.
 *
 * ATTEMPT 2
 * fast = fast.next.next
 * -> reached for the TORTOISE-AND-HARE, which finds the middle of a
 * list or detects a cycle. Different pattern, different problem.
 * Also NPEs whenever fast.next is null.
 *
 * while (fast != null && count != n)
 * -> STILL exits on a count, so slow still finished n steps from the
 * start. Doubling fast's speed changed nothing about where slow
 * landed. Same bug as attempt 1, differently decorated.
 *
 * slow.next.next = null
 * -> actively destructive. After slow.next = slow.next.next, slow.next
 * is the node AFTER the deleted one, so this truncates the list.
 * [1,2,3,4,5,6,7] with n=2: slow lands on node3, slow.next becomes
 * node5, then node5.next = null kills 6 and 7.
 *
 * MY ERROR, RECORDED
 * I said the phase-1 step count "isn't 2." It is 2, when phase 2 exits on
 * (fast.next != null). I was picturing (fast != null), which needs n+1, and
 * wrote "until fast has run out of list" as though that were one condition
 * when it is two. The answer given back — two steps — was right.
 *
 * ----------------------------------------------------------------------------
 * PATTERN LOG
 *
 * OPERATOR PAIRING — 4th occurrence
 * == null pairs with || ("bail out if null OR ...")
 * != null pairs with && ("go on if not null AND ...")
 * Correct in sortList on 22 Dec, wrong again here on 23 Dec. It has not
 * stuck. Put the two-line table at the TOP of notes.md, not buried.
 *
 * REACHING FOR THE WRONG PATTERN — new, and worth watching
 * fast.next.next is a real and useful pattern. It is simply not this
 * problem's. Before writing a two-pointer loop, say out loud what the two
 * pointers are FOR: a fixed gap (this problem), or different speeds
 * (middle, cycle detection). They look alike and solve nothing alike.
 *
 * GUARD CLAUSES — 2nd occurrence
 * Wrote an unneeded guard and got it wrong, as in sortList. Check whether
 * the constraints or the algorithm already cover the case before adding one.
 *
 * MOVING vs BUILDING — clean again. No occurrence this week.
 *
 * ----------------------------------------------------------------------------
 * REDO LIST: YES.
 * The gap idea needed explaining twice, and the second attempt repeated the
 * first attempt's root cause under a different pattern. That means the shape
 * is not yet internalised.
 *
 * Redo in 3 days, from blank. Before writing, state out loud: which pointer
 * moves in phase 1, what phase 2 stops on, and why phase 2 must not count.
 * Then test [1,2] with n=2 FIRST, before any other case.
 *
 * ============================================================================
 */

class Solution {
    public ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode slow = head;
        ListNode fast = head;

        // PHASE 1 — open the gap. Only fast moves. This loop counts.
        for (int i = 0; i < n; i++) {
            fast = fast.next;
        }

        // n equalled the length, so the head itself is the node to remove
        if (fast == null)
            return head.next;

        // PHASE 2 — slide together. Stops on the LIST ending, not a count.
        while (fast.next != null) {
            fast = fast.next;
            slow = slow.next;
        }

        slow.next = slow.next.next; // rewire past it; no detaching needed
        return head;
    }
}