package com.example.vacationapp.database;
import androidx.room.*;
import android.app.*;
import com.example.vacationapp.dao.*;
import com.example.vacationapp.entities.*;
import com.example.vacationapp.util.Callback;

import android.os.Handler;
import android.os.Looper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.concurrent.ExecutorService;

import java.util.concurrent.*;
import java.util.*;

public class VacationRepository {
    private final ExecutorService io = VacationDatabase.databaseWriteExecutor;
    private final Handler main = new Handler(Looper.getMainLooper());

    private ExcursionDao mExcursionDao;
    private VacationDao mVacationDao;
    private LodgingDao lodgingDao;
    private TransportDao transportDao;
    private ProfileDao profileDao;
    private List<Vacation> mAllVacations;
    private List<Excursion> mAllExcursions;
    private static int NUMBER_OF_THREADS=4;
    static final ExecutorService databaseExecutor=Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public VacationRepository(Application application) {
        VacationDatabase db=VacationDatabase.getDatabase(application);
        mExcursionDao=db.excursionDao();
        mVacationDao=db.vacationDao();
        lodgingDao = db.lodgingDao();
        transportDao = db.transportDao();
        profileDao = db.profileDao();
    }

    // might need to replace Consumer with Callback
    // verifying first, if needed will add public interface Callback<T> { void accept(T value); }
    public void insertVacationAsync(Vacation v, Runnable onDone) {
        io.execute(() -> {
            mVacationDao.insert(v);
            if (onDone != null) main.post(onDone);
        });
    }

    public void updateVacationAsync(Vacation v, Runnable onDone) {
        io.execute(() -> {
            mVacationDao.update(v);
            if (onDone != null) main.post(onDone);
        });
    }

    public void deleteVacationAsync(Vacation v, Runnable onDone) {
        io.execute(() -> {
            mVacationDao.delete(v);
            if (onDone != null) main.post(onDone);
        });
    }
    public void loadAllVacationsAsync(Callback<List<Vacation>> cb) {
        io.execute(() -> {
            List<Vacation> res = mVacationDao.getAllVacations();
            main.post(() -> cb.accept(res));
        });
    }
    public void recommendedAsync(Callback<List<Vacation>> cb) {
        io.execute(() -> {
            String region = null;
            UserProfile p = profileDao.getPrimary();
            if (p != null && p.preferredRegion != null && !p.preferredRegion.trim().isEmpty()) {
                region = p.preferredRegion;
            }
            List<Vacation> res = (region == null) ? mVacationDao.getAllVacations()
                    : mVacationDao.recommendByRegion(region);
            main.post(() -> cb.accept(res));
        });
    }

    public void searchVacationsAsync(String raw, Callback<List<Vacation>> cb) {
        final String q = "%" + (raw == null ? "" : raw.trim()) + "%";
        io.execute(() -> {
            List<Vacation> res = mVacationDao.search(q);
            main.post(() -> cb.accept(res));
        });
    }

    // loading crud
    public void insertLodging(Lodging l) { io.execute(() -> lodgingDao.insert(l)); }
    public List<Lodging> lodgingsFor(long vacationId) { return lodgingDao.forVacation(vacationId); }

    // transport crud
    public void insertTransport(Transport t) { io.execute(() -> transportDao.insert(t)); }
    public List<Transport> transportFor(long vacationId) { return transportDao.forVacation(vacationId); }

    // profile
    public UserProfile getPrimaryProfile() { return profileDao.getPrimary(); }
    public void upsertProfile(UserProfile p) {
        io.execute(() -> {
            UserProfile cur = profileDao.getPrimary();
            if (cur == null) profileDao.insert(p);
            else {
                p.id = cur.id;
                profileDao.update(p);
            }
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

//Vacation v = vacationRepository.getById(vacationId);
//if (!Validators.rangeWithin(v.getStartDate(), v.getEndDate(), departDate, returnDate)) {
//        Toast.makeText(this, "Transport dates must be within package dates", Toast.LENGTH_SHORT).show();
//    return;
//            } need to ensure dates fall within stay, pending where to add validator
