package cu.lt.joe.stk.fragments.additional_fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import cu.lt.joe.stk.adapters.crash_log.CrashLogsAdapter;
import cu.lt.joe.stk.databases.CrashLogsDatabaseHandler;
import cu.lt.joe.stk.databinding.CrashLogsListViewerLayoutBinding;
import cu.lt.joe.stk.objects.crash_log.CrashLogDateHeader;
import cu.lt.joe.stk.objects.crash_log.CrashLogItemCommon;
import cu.lt.joe.stk.objects.crash_log.CrashLogsByDate;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class CrashLogsViewerFragment extends Fragment
{
    private CrashLogsListViewerLayoutBinding binding;
    private Disposable crashLogsGroupsLoaderDisposable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        binding = CrashLogsListViewerLayoutBinding.inflate(inflater, container, false);

        crashLogsGroupsLoaderDisposable = Observable.create((ObservableOnSubscribe<ArrayList<CrashLogItemCommon>>) emitter -> {
                    ArrayList<CrashLogsByDate> crashLogsByDates = new CrashLogsDatabaseHandler(requireContext()).getCrashLogsGroups();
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
                .doOnComplete(() -> Snackbar.make(binding.getRoot(), "Crash logs loaded", Snackbar.LENGTH_LONG).show())
                .subscribe(crashLogsWithDates ->
                {
                    binding.crashLogsViewerRv.setAdapter(new CrashLogsAdapter(requireContext(), crashLogsWithDates));
                });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView()
    {
        if (crashLogsGroupsLoaderDisposable != null && !crashLogsGroupsLoaderDisposable.isDisposed())
            crashLogsGroupsLoaderDisposable.dispose();
        super.onDestroyView();
    }
}