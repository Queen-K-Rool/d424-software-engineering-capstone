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

    // Vacation async
    public void insertVacationReturningIdAsync(Vacation v, Callback<Long> cb) {
        io.execute(() -> {
            long id = mVacationDao.insert(v);      // Room returns row id
            main.post(() -> { if (cb != null) cb.accept(id); });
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
    // lodging async
    public void lodgingsForAsync(long vacationId, Callback<List<Lodging>> cb) {
        io.execute(() -> {
            List<Lodging> res = lodgingDao.forVacation(vacationId);
            main.post(() -> cb.accept(res));
        });
    }
    public void lodgingByIdAsync(long id, Callback<Lodging> cb) {
        io.execute(() -> {
            Lodging l = lodgingDao.getById(id);
            main.post(() -> cb.accept(l));
        });
    }
    public void insertLodgingAsync(Lodging l, Callback<Long> cb) {
        io.execute(() -> {
            long id = lodgingDao.insert(l); main.post(() -> { if (cb!=null) cb.accept(id); }); });
     //       List<Lodging> res = lodgingDao.forVacation(vacationId);
     //       main.post(() -> cb.accept(id));
     //   });  verifying if necessary to add to all dao calls
    }
    public void updateLodgingAsync(Lodging l, Runnable onDone) {
        io.execute(() -> { lodgingDao.update(l); if (onDone!=null) main.post(onDone); });
    }
    public void deleteLodgingAsync(Lodging l, Runnable onDone) {
        io.execute(() -> { lodgingDao.delete(l); if (onDone!=null) main.post(onDone); });
    }

    // transport async
    public void transportForAsync(long vacationId, Callback<List<Transport>> cb) {
        io.execute(() -> {
            List<Transport> res = transportDao.forVacation(vacationId);
            main.post(() -> cb.accept(res));
        });
    }
    public void transportByIdAsync(long id, Callback<Transport> cb) {
        io.execute(() -> {
            Transport t = transportDao.getById(id);
            main.post(() -> cb.accept(t));
        });
    }
    public void insertTransportAsync(Transport t, Callback<Long> cb) {
        io.execute(() -> { long id = transportDao.insert(t); main.post(() -> { if (cb!=null) cb.accept(id); }); });
    }
    public void updateTransportAsync(Transport t, Runnable onDone) {
        io.execute(() -> { transportDao.update(t); if (onDone!=null) main.post(onDone); });
    }
    public void deleteTransportAsync(Transport t, Runnable onDone) {
        io.execute(() -> { transportDao.delete(t); if (onDone!=null) main.post(onDone); });
    }
    // adding async for clearing field issues
    public void excursionsForVacationAsync(int vacationId, com.example.vacationapp.util.Callback<List<Excursion>> cb) {
        io.execute(() -> {
            List<Excursion> res = mExcursionDao.forVacation(vacationId);
            main.post(() -> cb.accept(res));
        });
    }

    public void vacationByIdAsync(int id, com.example.vacationapp.util.Callback<Vacation> cb) {
        io.execute(() -> {
            Vacation v = mVacationDao.getById(id);
            main.post(() -> cb.accept(v));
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
