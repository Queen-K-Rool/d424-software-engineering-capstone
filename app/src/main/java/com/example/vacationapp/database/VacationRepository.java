package com.example.vacationapp.database;
import androidx.room.*;
import android.app.*;
import com.example.vacationapp.dao.*;
import com.example.vacationapp.entities.*;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.concurrent.*;
import java.util.*;

public class VacationRepository {
    private final ExecutorService io = VacationDatabase.databaseWriteExecutor;
    private final Handler main = new Handler(Looper.getMainLooper());

    private ExcursionDao mExcursionDao;
    private VacationDao mVacationDao;
    private List<Vacation> mAllVacations;
    private List<Excursion> mAllExcursions;
    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor=Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public VacationRepository(Application application) {
        VacationDatabase db=VacationDatabase.getDatabase(application);
        mExcursionDao=db.excursionDao();
        mVacationDao=db.vacationDao();
    }
    // might need to replace Consumer with Callback
    // verifying first, if needed will add public interface Callback<T> { void accept(T value); }
    public void searchVacationsAsync(String raw, Consumer<List<Vacation>> callback) {
        final String q = "%" + (raw == null ? "" : raw.trim()) + "%";
        io.execute(() -> {
            List<Vacation> res = mVacationDao.search(q);
            main.post(() -> callback.accept(res));
        });
    }
    public void loadAllVacationsAsync(Consumer<List<Vacation>> callback) {
        io.execute(() -> {
            List<Vacation> res = mVacationDao.getAllVacations();
            main.post(() -> callback.accept(res));
        });
    }
    public List<Vacation>getmAllVacations(){
        databaseExecutor.execute(()->{
            mAllVacations=mVacationDao.getAllVacations();
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return mAllVacations;
    }
    public void insert(Vacation vacation){
        databaseExecutor.execute(()->{
            mVacationDao.insert(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void update(Vacation vacation){
        databaseExecutor.execute(()->{
            mVacationDao.update(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void delete(Vacation vacation){
        databaseExecutor.execute(()->{
            mVacationDao.delete(vacation);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public List<Excursion>getmAllExcursions(){
        databaseExecutor.execute(()->{
            mAllExcursions=mExcursionDao.getAllExcursions();
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mAllExcursions;
    }
    public List<Excursion>getAssociatedExcursions(int vacationID){
        databaseExecutor.execute(()->{
            mAllExcursions=mExcursionDao.getAssociatedExcursions(vacationID);
        });

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return mAllExcursions;
    }
    public void insert(Excursion excursion){
        databaseExecutor.execute(()->{
            mExcursionDao.insert(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void update(Excursion excursion){
        databaseExecutor.execute(()->{
            mExcursionDao.update(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void delete(Excursion excursion){
        databaseExecutor.execute(()->{
            mExcursionDao.delete(excursion);
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    // adding search ability
    public List<Vacation> searchVacations(String raw) {
        final String q = "%" + (raw == null ? "" : raw.trim()) + "%";
        databaseExecutor.execute(() -> {  });
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        return mVacationDao.search(q);
    }


}


