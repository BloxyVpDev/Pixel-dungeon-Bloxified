package com.example.game.engine

import com.example.game.model.DungeonLevel
import com.example.game.model.GridPos
import java.util.ArrayDeque
import kotlin.math.abs

object PathfindingAndFov {

    val DIRS_8 = listOf(
        GridPos(0, -1), GridPos(1, 0), GridPos(0, 1), GridPos(-1, 0),
        GridPos(1, -1), GridPos(1, 1), GridPos(-1, 1), GridPos(-1, -1)
    )

    val DIRS_4 = listOf(
        GridPos(0, -1), GridPos(1, 0), GridPos(0, 1), GridPos(-1, 0)
    )

    fun computeFov(level: DungeonLevel, originX: Int, originY: Int, radius: Int) {
        for (i in level.visible.indices) level.visible[i] = false
        val rSq = radius * radius + radius
        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                val tx = originX + dx
                val ty = originY + dy
                if (!level.inBounds(tx, ty)) continue
                if (dx * dx + dy * dy <= rSq && hasLineOfSight(level, originX, originY, tx, ty)) {
                    val idx = level.idx(tx, ty)
                    level.visible[idx] = true
                    level.explored[idx] = true
                }
            }
        }
    }

    fun hasLineOfSight(level: DungeonLevel, x0: Int, y0: Int, x1: Int, y1: Int): Boolean {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx - dy
        while (cx != x1 || cy != y1) {
            if (!(cx == x0 && cy == y0) && level.tileAt(cx, cy).blocksLos) {
                return false
            }
            val e2 = err * 2
            if (e2 > -dy) { err -= dy; cx += sx }
            if (e2 < dx) { err += dx; cy += sy }
        }
        return true
    }

    fun traceBallistica(level: DungeonLevel, x0: Int, y0: Int, x1: Int, y1: Int, stopAtMob: Boolean = true): GridPos {
        var cx = x0
        var cy = y0
        var lastValid = GridPos(x0, y0)
        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx - dy
        var steps = 0
        while ((cx != x1 || cy != y1) && steps < 40) {
            steps++
            val e2 = err * 2
            if (e2 > -dy) { err -= dy; cx += sx }
            if (e2 < dx) { err += dx; cy += sy }
            if (!level.inBounds(cx, cy)) return lastValid
            val tile = level.tileAt(cx, cy)
            if (!tile.passable && tile != com.example.game.model.Tile.CHASM) return lastValid
            lastValid = GridPos(cx, cy)
            if (stopAtMob && level.mobAt(cx, cy) != null) return lastValid
        }
        return lastValid
    }

    fun findPath(
        level: DungeonLevel,
        start: GridPos,
        goal: GridPos,
        allowGoalMob: Boolean = true,
        avoidTraps: Boolean = true,
        maxVisited: Int = 900
    ): List<GridPos> {
        if (start == goal) return emptyList()
        if (!level.inBounds(goal.x, goal.y)) return emptyList()
        val width = level.width
        val visited = BooleanArray(width * level.height)
        val parent = IntArray(width * level.height) { -1 }
        val q: ArrayDeque<GridPos> = ArrayDeque()
        q.add(start)
        visited[level.idx(start.x, start.y)] = true
        var count = 0

        while (q.isNotEmpty() && count < maxVisited) {
            val cur = q.poll() ?: break
            count++
            if (cur == goal) break
            for (d in DIRS_8) {
                val nx = cur.x + d.x
                val ny = cur.y + d.y
                if (!level.inBounds(nx, ny)) continue
                val nIdx = level.idx(nx, ny)
                if (visited[nIdx]) continue
                val next = GridPos(nx, ny)
                val tile = level.tileAt(nx, ny)
                val isGoal = next == goal
                val canStep = when {
                    isGoal && tile.passable -> true
                    isGoal && tile == com.example.game.model.Tile.LOCKED_DOOR -> true
                    !tile.passable -> false
                    avoidTraps && tile == com.example.game.model.Tile.TRAP_VISIBLE && !isGoal -> false
                    level.mobAt(nx, ny) != null && !(isGoal && allowGoalMob) -> false
                    // Avoid diagonal corner-cutting through walls
                    d.x != 0 && d.y != 0 && (!level.tileAt(cur.x + d.x, cur.y).passable || !level.tileAt(cur.x, cur.y + d.y).passable) -> false
                    else -> true
                }
                if (!canStep) continue
                visited[nIdx] = true
                parent[nIdx] = level.idx(cur.x, cur.y)
                q.add(next)
            }
        }

        val goalIdx = level.idx(goal.x, goal.y)
        if (!visited[goalIdx]) return emptyList()
        val path = mutableListOf<GridPos>()
        var curIdx = goalIdx
        val startIdx = level.idx(start.x, start.y)
        while (curIdx != startIdx && curIdx != -1) {
            val px = curIdx % width
            val py = curIdx / width
            path.add(GridPos(px, py))
            curIdx = parent[curIdx]
        }
        return path.reversed()
    }

    fun nextStepToward(level: DungeonLevel, from: GridPos, to: GridPos, ignoreMobs: Boolean = false): GridPos? {
        if (!ignoreMobs) {
            val path = findPath(level, from, to, allowGoalMob = true, avoidTraps = false, maxVisited = 220)
            if (path.isNotEmpty()) return path.first()
        }
        var best: GridPos? = null
        var bestDist = from.distSq(to)
        for (d in DIRS_8) {
            val nx = from.x + d.x
            val ny = from.y + d.y
            if (!level.inBounds(nx, ny)) continue
            if (!level.tileAt(nx, ny).passable) continue
            if (!ignoreMobs && level.mobAt(nx, ny) != null && GridPos(nx, ny) != to) continue
            val cand = GridPos(nx, ny)
            val dist = cand.distSq(to)
            if (dist < bestDist) {
                bestDist = dist
                best = cand
            }
        }
        return best
    }
}
