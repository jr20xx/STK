package cu.lt.joe.stk.fragments.additional_fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import cu.lt.joe.stk.adapters.crash_log.CrashLogsAdapter;
import cu.lt.joe.stk.databinding.CrashLogsListViewerLayoutBinding;
import cu.lt.joe.stk.view_models.CrashLogsViewModel;

public class CrashLogsViewerFragment extends Fragment
{
    private CrashLogsListViewerLayoutBinding binding;
    private CrashLogsViewModel crashLogsViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        binding = CrashLogsListViewerLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        crashLogsViewModel = new ViewModelProvider(this).get(CrashLogsViewModel.class);
        crashLogsViewModel.isLoadingCrashLogsData().observe(getViewLifecycleOwner(), isLoadingCrashLogsData -> {
            binding.loadingProgressIndicator.setVisibility(isLoadingCrashLogsData ? View.VISIBLE : View.GONE);
            binding.crashLogsViewerRv.setVisibility(isLoadingCrashLogsData ? View.GONE : View.VISIBLE);
        });

        crashLogsViewModel.getCrashLogs().observe(getViewLifecycleOwner(), crashLogsWithDatesList -> {
            if (crashLogsWithDatesList != null && binding.crashLogsViewerRv.getAdapter() == null)
                binding.crashLogsViewerRv.setAdapter(new CrashLogsAdapter(requireContext(), crashLogsWithDatesList));
        });
    }

    @Override
    public void onDestroyView()
    {
        super.onDestroyView();
        binding = null;
    }
}