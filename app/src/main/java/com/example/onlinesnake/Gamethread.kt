package com.example.onlinesnake

import android.util.Log
import com.example.onlinesnake.GlobalData.grid
import java.security.SecureRandom

class Gamethread: Thread() {
   val rnd = SecureRandom()
   @Volatile
   var Runing = true
   //
   override fun run() {
      while (Runing){
         step()
         Log.i("FPS", GlobalData.fraim.toString())
         GlobalData.fraim = 0
         sleep(500)
      }
   }
   private fun step(){
      for (i in 1..10) {
         val i1 = rnd.nextInt(200)
         val i2 = rnd.nextInt(200)
         if (grid[i1][i2] == 0.toByte())
            grid[i1][i2] = -1
      }

      val snakes = GlobalData.snakes
      for (i in snakes){
         if (i.alive)
            i.alive = i.next()
      }
   }
}