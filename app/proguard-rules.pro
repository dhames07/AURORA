# Keep Room generated database metadata intact while allowing normal R8 optimization.
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
