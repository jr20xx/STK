package cu.lt.joe.stk.fragments.additional_fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import cu.lt.joe.stk.adapters.crash_log.CrashLogsAdapter;
import cu.lt.joe.stk.databinding.CrashLogsListViewerLayoutBinding;
import cu.lt.joe.stk.view_models.CrashLogsViewModel;

public class CrashLogsViewerFragment extends Fragment
{
    private final RecyclerView.AdapterDataObserver crashLogsDeletionObserver = new RecyclerView.AdapterDataObserver()
    {
        @Override
        public void onChanged()
        {
            showEmptyListPlaceholderIfNeeded();
        }

        @Override
        public void onItemRangeInserted(int positionStart, int itemCount)
        {
            showEmptyListPlaceholderIfNeeded();
        }

        @Override
        public void onItemRangeRemoved(int positionStart, int itemCount)
        {
            showEmptyListPlaceholderIfNeeded();
        }
    };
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
            if (isLoadingCrashLogsData)
            {
                binding.crashLogsViewerRv.setVisibility(View.GONE);
                binding.emptyListPlaceholderContainer.setVisibility(View.GONE);
            }
            else
                showEmptyListPlaceholderIfNeeded();
        });

        crashLogsViewModel.getCrashLogs().observe(getViewLifecycleOwner(), crashLogsWithDatesList -> {
            if (crashLogsWithDatesList != null && binding.crashLogsViewerRv.getAdapter() == null)
            {
                CrashLogsAdapter crashLogsAdapter = new CrashLogsAdapter(requireContext(), crashLogsWithDatesList);
                crashLogsAdapter.registerAdapterDataObserver(crashLogsDeletionObserver);
                binding.crashLogsViewerRv.setAdapter(crashLogsAdapter);
                showEmptyListPlaceholderIfNeeded();
            }
        });
    }

    private void showEmptyListPlaceholderIfNeeded()
    {
        if (binding != null && crashLogsViewModel != null && Boolean.FALSE.equals(crashLogsViewModel.isLoadingCrashLogsData().getValue()))
        {
            RecyclerView.Adapter<?> currentAdapter = binding.crashLogsViewerRv.getAdapter();
            boolean isListEmpty = currentAdapter == null || currentAdapter.getItemCount() == 0;
            binding.emptyListPlaceholderContainer.setVisibility(isListEmpty ? View.VISIBLE : View.GONE);
            binding.crashLogsViewerRv.setVisibility(isListEmpty ? View.GONE : View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView()
    {
        super.onDestroyView();
        RecyclerView.Adapter<?> currentAdapter = binding.crashLogsViewerRv.getAdapter();
        if (currentAdapter != null)
            currentAdapter.unregisterAdapterDataObserver(crashLogsDeletionObserver);
        binding = null;
    }
}