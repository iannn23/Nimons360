import com.nimons360.app.data.local.dao.FamilyDao

/**
 * Database lokal menggunakan Room
 */
@Database(entities = [PinnedFamily::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
}