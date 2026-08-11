package com.example.onlinesnake

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.LinearLayout
import kotlin.math.min

class MainActivity : Activity(){
   override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)

      setContentView(R.layout.activity_main)
   }

   override fun onContentChanged() {
      super.onContentChanged()

      val mainLayout = findViewById<LinearLayout>(R.id.main)
      mainLayout.orientation = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
         LinearLayout.HORIZONTAL
      } else {
         LinearLayout.VERTICAL
      }
   }

      fun onClickUp(view: View) = setDirection(0)
      fun onClickLeft(view: View) = setDirection(1)
      fun onClickDown(view: View) = setDirection(2)
      fun onClickRight(view: View) = setDirection(3)

   fun setDirection(direction: Int) {
      val snake = GlobalData.mySnake ?: return
      val x = snake.position.x
      val y = snake.position.y

      val canMove = when (direction) {
         0 -> y > 0 && GlobalData.grid[x][y - 1] < 1
         1 -> x > 0 && GlobalData.grid[x - 1][x] < 1
         2 -> y < 199 && GlobalData.grid[x][y + 1] < 1
         3 -> x < 199 && GlobalData.grid[x + 1][y] < 1
         else -> false
      }

      if (canMove) {
         snake.direction = direction
      }
   }

}

class GameSckrinSurfaceView(context: Context, attrs: AttributeSet) : SurfaceView(context, attrs), SurfaceHolder.Callback {
   var drawingThread: DrawingThread? = null

   init {
      holder.addCallback(this)
   }

   override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
      val width = MeasureSpec.getSize(widthMeasureSpec)
      val height = MeasureSpec.getSize(heightMeasureSpec)

      val minSize = min(width, height)
      setMeasuredDimension(minSize, minSize)
   }

   override fun onTouchEvent(event: MotionEvent?): Boolean {
      if (GlobalData.mySnake != null)
         return super.onTouchEvent(event)

      Log.d("Snake Status", "snake start")

      val snake = Snake()
      snake.thisPlayer = true
      snake.position.x = 100
      snake.position.y = 100
      GlobalData.snakes.add(snake)
      GlobalData.mySnake = snake
      GlobalData.gamethread.start()

      return true
   }

   override fun surfaceCreated(holder: SurfaceHolder) {
      drawingThread = DrawingThread(holder)
      drawingThread?.isRunning = true
      drawingThread?.start()
   }

   override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
   }

   override fun surfaceDestroyed(holder: SurfaceHolder) {
      var retry = true
      drawingThread?.isRunning = false

      while (retry) {
         try {
            drawingThread?.join()
            retry = false
         } catch (e: InterruptedException) {
            e.printStackTrace()
         }
      }
   }
}

class DrawingThread(val surfaceHolder: SurfaceHolder) : Thread(){
   private val squarePaint = Paint()
   private val paint = Paint().apply {
      color = Color.WHITE
      textSize = 100f
      textAlign = Paint.Align.CENTER
   }

   public var isRunning: Boolean = true

   override fun run() {


      while (isRunning) {
         var canvas: Canvas? = null
         try {
            canvas = surfaceHolder.lockCanvas()


            if (canvas != null) {
               synchronized(surfaceHolder) {
                  canvas.drawColor(Color.BLACK)
                  if (GlobalData.mySnake == null) {
                     canvas.drawText(
                        "Начнем?",
                        canvas.width / 2f,
                        canvas.height / 2f,
                        paint
                     )
                  } else {
                     val snake = GlobalData.mySnake
                     val grid = GlobalData.grid
                     if (snake != null) {
                        val centerX = snake.position.x
                        val centerY = snake.position.y


                        for (dx in -10..10) {
                           for (dy in -10..10) {
                              val mapX = centerX + dx
                              val mapY = centerY + dy

                              val screenX = dx + 10
                              val screenY = dy + 10

                              if (grid[mapX][mapY] > 0){
                                 squarePaint.color = Color.GREEN
                              }else if (grid[mapX][mapY] < 0){
                                 squarePaint.color = Color.RED
                              }else{
                                 val colorVal = ((mapX + mapY) and 1) * 50
                                 squarePaint.color = Color.rgb(colorVal, colorVal, colorVal)
                              }

                              drawSquare(canvas, screenX, screenY, squarePaint)
                           }
                        }
                     }
                  }
               }
            }
            else
               Thread.sleep(100)
         } finally {
            GlobalData.fraim ++
            if (canvas != null) {
               surfaceHolder.unlockCanvasAndPost(canvas)
            }
         }
      }
   }
   private fun drawSquare(canvas: Canvas, screenX: Int, screenY: Int, paint: Paint) {
      val cellSize = canvas.width / 21f

      val left = screenX * cellSize
      val top = screenY * cellSize
      val right = left + cellSize
      val bottom = top + cellSize

      canvas.drawRect(left, top, right, bottom, paint)
   }
}