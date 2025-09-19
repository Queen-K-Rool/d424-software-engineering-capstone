package com.example.vacationapp.database;

import androidx.room.*;

import android.app.*;

import com.example.vacationapp.dao.*;
import com.example.vacationapp.entities.*;
import com.example.vacationapp.util.Callback;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.concurrent.ExecutorService;
import java.util.Collections;
import java.util.concurrent.*;
import java.util.concurrent.*;
import java.util.*;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

import android.util.Log;

public class VacationRepository {
    private final ExecutorService io = VacationDatabase.databaseWriteExecutor;
    private final Handler main = new Handler(Looper.getMainLooper());

    private ExcursionDao mExcursionDao;
    private VacationDao mVacationDao;
    private LodgingDao lodgingDao;
    private TransportDao transportDao;
    private ProfileDao profileDao;
    private final SharedPreferences prefs;
    private List<Vacation> mAllVacations;
    private List<Excursion> mAllExcursions;
    private static int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_CURRENT_USER_ID = "current_user_id";
    private static final String TAG = "VacationRepository";

    public VacationRepository(Application application) {
        VacationDatabase db = VacationDatabase.getDatabase(application);
        mExcursionDao = db.excursionDao();
        mVacationDao = db.vacationDao();
        lodgingDao = db.lodgingDao();
        transportDao = db.transportDao();
        profileDao = db.profileDao();
        // adding a try/catch for adding security feature in user profile
        SharedPreferences tmpPrefs;
        try {
            MasterKey mk = new MasterKey.Builder(application, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            tmpPrefs = EncryptedSharedPreferences.create(
                    application,
                    PREFS_NAME,
                    mk,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            Log.w(TAG, "EncryptedSharedPreferences unavailable, falling back to regular SharedPreferences", e);
            tmpPrefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        prefs = tmpPrefs;
    }

    // vacation async
    public void insertVacationReturningIdAsync(Vacation v, Callback<Long> cb) {
        io.execute(() -> {
            long id = mVacationDao.insert(v);
            main.post(() -> {
                if (cb != null) cb.accept(id);
            });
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
            long id = lodgingDao.insert(l);
            main.post(() -> {
                if (cb != null) cb.accept(id);
            });
        });
        //       List<Lodging> res = lodgingDao.forVacation(vacationId);
        //       main.post(() -> cb.accept(id));
        //   });  verifying if necessary to add to all dao calls
    }

    public void updateLodgingAsync(Lodging l, Runnable onDone) {
        io.execute(() -> {
            lodgingDao.update(l);
            if (onDone != null) main.post(onDone);
        });
    }

    public void deleteLodgingAsync(Lodging l, Runnable onDone) {
        io.execute(() -> {
            lodgingDao.delete(l);
            if (onDone != null) main.post(onDone);
        });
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
        io.execute(() -> {
            long id = transportDao.insert(t);
            main.post(() -> {
                if (cb != null) cb.accept(id);
            });
        });
    }

    public void updateTransportAsync(Transport t, Runnable onDone) {
        io.execute(() -> {
            transportDao.update(t);
            if (onDone != null) main.post(onDone);
        });
    }

    public void deleteTransportAsync(Transport t, Runnable onDone) {
        io.execute(() -> {
            transportDao.delete(t);
            if (onDone != null) main.post(onDone);
        });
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
    public void insertLodging(Lodging l) {
        io.execute(() -> lodgingDao.insert(l));
    }

    public List<Lodging> lodgingsFor(long vacationId) {
        return lodgingDao.forVacation(vacationId);
    }

    // transport crud
    public void insertTransport(Transport t) {
        io.execute(() -> transportDao.insert(t));
    }

    public List<Transport> transportFor(long vacationId) {
        return transportDao.forVacation(vacationId);
    }

    // profile creation on homepage

    public void signInOrCreateAsync(String name, String email, com.example.vacationapp.util.Callback<UserProfile> cb) {
        io.execute(() -> {

            UserProfile found = profileDao.findByEmail(email);
            if (found == null) {
                UserProfile fresh = new UserProfile(
                        0L,
                        name == null ? "" : name.trim(),
                        email == null ? "" : email.trim(),
                        null,
                        null,
                        false
                );
                long id = profileDao.insert(fresh);
                fresh.id = id;
                saveCurrentUserId(id);
                if (cb != null) main.post(() -> cb.accept(fresh));
            } else {
                saveCurrentUserId(found.id);
                if (cb != null) main.post(() -> cb.accept(found));
            }
        });
    }

    public void currentUserAsync(com.example.vacationapp.util.Callback<UserProfile> cb) {
        io.execute(() -> {
            long id = getCurrentUserId();
            UserProfile p = (id > 0) ? profileDao.findById(id) : null;
            if (cb != null) main.post(() -> cb.accept(p));
        });
    }

    public long getCurrentUserId() {
        return prefs.getLong(KEY_CURRENT_USER_ID, -1L);
    }

    public void saveCurrentUserId(long id) {
        prefs.edit().putLong(KEY_CURRENT_USER_ID, id).apply();
    }

    public UserProfile getPrimaryProfile() {
        return profileDao.getPrimary();
    }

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

    public List<Vacation> getmAllVacations() {
        try {
            return databaseExecutor
                    .submit(() -> mVacationDao.getAllVacations())
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "getmAllVacations failed", e);
            return Collections.emptyList();
        }
    }

    public void insert(Vacation vacation) {
        try {
            databaseExecutor
                    .submit(() -> { mVacationDao.insert(vacation); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "insert Vacation failed", e);
        }
    }

    public void update(Vacation vacation) {
        try {
            databaseExecutor
                    .submit(() -> { mVacationDao.update(vacation); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "update Vacation failed", e);
        }
    }

    public void delete(Vacation vacation) {
        try {
            databaseExecutor
                    .submit(() -> { mVacationDao.delete(vacation); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "delete Vacation failed", e);
        }
    }

    public List<Excursion> getmAllExcursions() {
        try {
            return databaseExecutor
                    .submit(() -> mExcursionDao.getAllExcursions())
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "getmAllExcursions failed", e);
            return Collections.emptyList();
        }
    }

    public List<Excursion> getAssociatedExcursions(int vacationID) {
        try {
            return databaseExecutor
                    .submit(() -> mExcursionDao.getAssociatedExcursions(vacationID))
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "getAssociatedExcursions failed", e);
            return Collections.emptyList();
        }
    }

    public void insert(Excursion excursion) {
        try {
            databaseExecutor
                    .submit(() -> { mExcursionDao.insert(excursion); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "insert Excursion failed", e);
        }
    }

    public void update(Excursion excursion) {
        try {
            databaseExecutor
                    .submit(() -> { mExcursionDao.update(excursion); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "update Excursion failed", e);
        }
    }

    public void delete(Excursion excursion) {
        try {
            databaseExecutor
                    .submit(() -> { mExcursionDao.delete(excursion); return null; })
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "delete Excursion failed", e);
        }
    }

    public void insertExcursionAsync(Excursion e, Runnable onDone) {
        io.execute(() -> {
            mExcursionDao.insert(e);
            if (onDone != null) main.post(onDone);
        });
    }

    public void updateExcursionAsync(Excursion e, Runnable onDone) {
        io.execute(() -> {
            mExcursionDao.update(e);
            if (onDone != null) main.post(onDone);
        });
    }

    public void deleteExcursionAsync(Excursion e, Runnable onDone) {
        io.execute(() -> {
            mExcursionDao.delete(e);
            if (onDone != null) main.post(onDone);
        });
    }


    // adding search ability
    public List<Vacation> searchVacations(String raw) {
        final String q = "%" + (raw == null ? "" : raw.trim()) + "%";
        try {
            return databaseExecutor
                    .submit(() -> mVacationDao.search(q))
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Log.e(TAG, "searchVacations failed", e);
            return Collections.emptyList();
        }
    }


}

