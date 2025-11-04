package com.example.d308project.database;

import android.app.Application;
import com.example.d308project.dao.ExcursionDAO;
import com.example.d308project.dao.VacationDAO;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
//database
//Repository class acts as single point of truth to facilitate scalability
public class Repository {
    private final ExcursionDAO excursionDAO;
    private final VacationDAO vacationDAO;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public Repository(Application application) {
        VacationDatabaseBuilder db = VacationDatabaseBuilder.getDatabase(application);
        excursionDAO = db.excursionDAO();
        vacationDAO = db.vacationDAO();
    }

    public List<Vacation> getAllVacations() {
        try {
            Future<List<Vacation>> future = databaseExecutor.submit(() -> vacationDAO.getAllVacations());
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public List<Excursion> getAllExcursions() {
        try {
            Future<List<Excursion>> future = databaseExecutor.submit(() -> excursionDAO.getAllExcursions());
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public List<Excursion> getAssociatedExcursions(int vacationID) {
        try {
            Future<List<Excursion>> future = databaseExecutor.submit(() -> excursionDAO.getAssociatedExcursions(vacationID));
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    //add, modify, and delete data
    public void insert(Vacation vacation) { databaseExecutor.execute(() -> vacationDAO.insert(vacation)); }
    public void update(Vacation vacation) { databaseExecutor.execute(() -> vacationDAO.update(vacation)); }
    public void delete(Vacation vacation) { databaseExecutor.execute(() -> vacationDAO.delete(vacation)); }
    public void insert(Excursion excursion) { databaseExecutor.execute(() -> excursionDAO.insert(excursion)); }
    public void update(Excursion excursion) { databaseExecutor.execute(() -> excursionDAO.update(excursion)); }
    public void delete(Excursion excursion) { databaseExecutor.execute(() -> excursionDAO.delete(excursion)); }
}
