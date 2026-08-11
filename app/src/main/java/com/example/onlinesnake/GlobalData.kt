package com.example.onlinesnake
import android.graphics.Color
import com.example.onlinesnake.Gamethread


import java.util.UUID
class Point(
    var x: Int = 0,
    var y: Int = 0
)

class Snake {
    var alive: Boolean = true
    val id: String = UUID.randomUUID().toString()
    var position: Point = Point()
    var direction: Int = 0 // 0-up, 1-left, 2-down, 3-right
    var tail: MutableList<Point> = mutableListOf()
    var len: Int = 0
    var thisPlayer: Boolean = false

    fun next(): Boolean {
        val nextPoint = Point(position.x, position.y)
        when (direction) {
            0 -> nextPoint.y = position.y - 1
            1 -> nextPoint.x = position.x - 1
            2 -> nextPoint.y = position.y + 1
            3 -> nextPoint.x = position.x + 1
        }

        if (nextPoint.x < 1 || nextPoint.x >= 199 || nextPoint.y < 0 || nextPoint.y >= 200) {
            return false
        }

        val nextCell = GlobalData.grid[nextPoint.x][nextPoint.y]

        if (nextCell > 0) {
            return false
        } else if (nextCell < 0) {
            len += 1
        }

        tail.add(0, Point(position.x, position.y))
        position = nextPoint

        GlobalData.grid[position.x][position.y] = 1

        while (tail.size > len) {
            val removedPoint = tail.removeAt(tail.size - 1)
            GlobalData.grid[removedPoint.x][removedPoint.y] = 0
        }

        return true
    }
}

object GlobalData {
    var fraim: Byte = 0
    var gamethread = Gamethread()
    var grid: Array<ByteArray> = Array(200) { ByteArray(200) }
    var snakes: MutableList<Snake> = mutableListOf()
    var mySnake: Snake? = null
}