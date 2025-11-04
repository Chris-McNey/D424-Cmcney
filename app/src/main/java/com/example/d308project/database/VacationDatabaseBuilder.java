package com.example.d308project.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.d308project.dao.ExcursionDAO;
import com.example.d308project.dao.VacationDAO;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SupportFactory;

//Database with entities and DAOs abstract SQL to facilitate scalability
@Database(entities = {Vacation.class, Excursion.class}, version = 5, exportSchema = false)
public abstract class VacationDatabaseBuilder extends RoomDatabase {
    private static volatile VacationDatabaseBuilder INSTANCE;

    public abstract VacationDAO vacationDAO();
    public abstract ExcursionDAO excursionDAO();

    public static VacationDatabaseBuilder getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (VacationDatabaseBuilder.class) {
                if (INSTANCE == null) {
                    final byte[] passphrase = SQLiteDatabase.getBytes("MySecurePassphrase".toCharArray());
                    final SupportFactory factory = new SupportFactory(passphrase);

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    VacationDatabaseBuilder.class,
                                    "MyVacationDatabase.db"
                            )
                            //SQLCipher encryption
                            .openHelperFactory(factory)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
