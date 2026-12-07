package cu.lt.joe.stk.view_models;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.ArrayList;
import cu.lt.joe.stk.databases.CrashLogsDatabaseHandler;
import cu.lt.joe.stk.objects.crash_log.CrashLogDateHeader;
import cu.lt.joe.stk.objects.crash_log.CrashLogItemCommon;
import cu.lt.joe.stk.objects.crash_log.CrashLogsByDate;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class CrashLogsViewModel extends AndroidViewModel
{
    private final MutableLiveData<ArrayList<CrashLogItemCommon>> crashLogsArrayMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingCrashLogsData = new MutableLiveData<>(false);
    private Disposable crashLogsDataLoaderDisposable;
    private boolean loadRequested;

    public CrashLogsViewModel(@NonNull Application application)
    {
        super(application);
    }

    private void fillCrashLogsLiveData()
    {
        loadingCrashLogsData.setValue(true);
        crashLogsDataLoaderDisposable = Observable.create((ObservableOnSubscribe<ArrayList<CrashLogItemCommon>>) emitter -> {
                    ArrayList<CrashLogsByDate> crashLogsByDates = new CrashLogsDatabaseHandler(getApplication()).getCrashLogsGroups();
                    ArrayList<CrashLogItemCommon> crashLogsWithDates = new ArrayList<>();
                    for (CrashLogsByDate crashLogsByDate : crashLogsByDates)
                    {
                        crashLogsWithDates.add(new CrashLogDateHeader(crashLogsByDate.getFormattedDate()));
                        crashLogsWithDates.addAll(crashLogsByDate.getCrashLogs());
                    }
                    emitter.onNext(crashLogsWithDates);
                    emitter.onComplete();
                })
                .subscribeOn(Schedulers.io())
                .observeOn(io.reactivex.rxjava3.android.schedulers.AndroidSchedulers.mainThread())
                .subscribe(crashLogsWithDates ->
                {
                    crashLogsArrayMutableLiveData.setValue(crashLogsWithDates);
                    loadingCrashLogsData.setValue(false);
                }, error -> loadingCrashLogsData.setValue(false));
    }

    public LiveData<ArrayList<CrashLogItemCommon>> getCrashLogs()
    {
        if (!loadRequested)
        {
            loadRequested = true;
            fillCrashLogsLiveData();
        }
        return crashLogsArrayMutableLiveData;
    }

    public LiveData<Boolean> isLoadingCrashLogsData()
    {
        return loadingCrashLogsData;
    }

    @Override
    protected void onCleared()
    {
        super.onCleared();
        if (crashLogsDataLoaderDisposable != null && !crashLogsDataLoaderDisposable.isDisposed())
            crashLogsDataLoaderDisposable.dispose();
    }
}