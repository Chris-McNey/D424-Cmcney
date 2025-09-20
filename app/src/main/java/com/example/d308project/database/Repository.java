package com.example.d308project.database;

import android.app.Application;

import com.example.d308project.dao.ExcursionDAO;
import com.example.d308project.dao.VacationDAO;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Repository {
    private final ExcursionDAO ExcursionDAO;
    private final VacationDAO VacationDAO;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public Repository(Application application) {
        VacationDatabaseBuilder db = VacationDatabaseBuilder.getDatabase(application);
        ExcursionDAO = db.excursionDAO();
        VacationDAO = db.vacationDAO();
    }

    public List<Vacation> getAllVacations() {
        try {
            Future<List<Vacation>> future = databaseExecutor.submit(new Callable<List<Vacation>>() {
                @Override
                public List<Vacation> call() {
                    return VacationDAO.getAllVacations();
                }
            });
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<Excursion> getAllExcursions() {
        try {
            Future<List<Excursion>> future = databaseExecutor.submit(new Callable<List<Excursion>>() {
                @Override
                public List<Excursion> call() {
                    return ExcursionDAO.getAllExcursions();
                }
            });
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<Excursion> getAssociatedExcursions(int vacationID) {
        try {
            Future<List<Excursion>> future = databaseExecutor.submit(new Callable<List<Excursion>>() {
                @Override
                public List<Excursion> call() {
                    return ExcursionDAO.getAssociatedExcursions(vacationID);
                }
            });
            return future.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void insert(Vacation vacation) {
        databaseExecutor.execute(() -> VacationDAO.insert(vacation));
    }

    public void update(Vacation vacation) {
        databaseExecutor.execute(() -> VacationDAO.update(vacation));
    }

    public void delete(Vacation vacation) {
        databaseExecutor.execute(() -> VacationDAO.delete(vacation));
    }

    public void insert(Excursion excursion) {
        databaseExecutor.execute(() -> ExcursionDAO.insert(excursion));
    }

    public void update(Excursion excursion) {
        databaseExecutor.execute(() -> ExcursionDAO.update(excursion));
    }

    public void delete(Excursion excursion) {
        databaseExecutor.execute(() -> ExcursionDAO.delete(excursion));
    }
}
