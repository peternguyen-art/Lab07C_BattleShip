package battleship;

/**
 * Counter.java
 * Manages all game counters and tracks streaks.
 */
public class Counter {

    private int missCnt;       // [0-5] - Misses in a row
    private int strikeCnt;     // [0-3] - Miss streaks (max 3 allowed)
    private int totalMiss;     // [0-83]
    private int totalHit;      // [0-17] - Total required to win

    public Counter() {
        reset();
    }

    public void reset() {
        missCnt = 0;
        strikeCnt = 0;
        totalMiss = 0;
        totalHit = 0;
    }

    /** Updates total hits and checks for win condition. */
    public boolean updateHitCount() {
        totalHit++;
        missCnt = 0;
        return totalHit == 17;
    }

    /** Updates total misses and checks for loss (strike-out) condition. */
    public boolean updateMissCount() {
        missCnt++;
        totalMiss++;

        if (missCnt == 5) {
            strikeCnt++;
            missCnt = 0;
            return strikeCnt == 3;
        }
        return false;
    }

    public int getMissCnt() { return missCnt; }
    public int getStrikeCnt() { return strikeCnt; }
    public int getTotalMiss() { return totalMiss; }
    public int getTotalHit() { return totalHit; }
}