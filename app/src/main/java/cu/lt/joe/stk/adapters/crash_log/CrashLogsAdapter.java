package cu.lt.joe.stk.adapters.crash_log;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.ChangeBounds;
import androidx.transition.Fade;
import androidx.transition.TransitionManager;
import androidx.transition.TransitionSet;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import cu.lt.joe.stk.R;
import cu.lt.joe.stk.databases.CrashLogsDatabaseHandler;
import cu.lt.joe.stk.databinding.CrashLogItemLayoutBinding;
import cu.lt.joe.stk.databinding.CrashLogViewerLayoutBinding;
import cu.lt.joe.stk.interfaces.OnCrashLogItemTransactionListener;
import cu.lt.joe.stk.objects.crash_log.CrashLog;
import cu.lt.joe.stk.objects.crash_log.CrashLogItemOption;
import cu.lt.joe.stk.utils.Utils;

public class CrashLogsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>
{
    private final Context context;
    private final ArrayList<CrashLog> crashLogsArrayList;

    public CrashLogsAdapter(Context context, ArrayList<CrashLog> crashLogsArrayList)
    {
        this.context = context;
        this.crashLogsArrayList = crashLogsArrayList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        return new CrashLogsViewHolder(CrashLogItemLayoutBinding.inflate(LayoutInflater.from(context), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position)
    {
        ((CrashLogsViewHolder) holder).bindCrashLogAtIndex(position);
    }

    @Override
    public int getItemCount()
    {
        return crashLogsArrayList.size();
    }

    private class CrashLogsViewHolder extends RecyclerView.ViewHolder
    {
        private final CrashLogItemLayoutBinding itemViewBinding;

        public CrashLogsViewHolder(CrashLogItemLayoutBinding itemViewBinding)
        {
            super(itemViewBinding.getRoot());
            this.itemViewBinding = itemViewBinding;
        }

        public void bindCrashLogAtIndex(int index)
        {
            CrashLog crashLog = crashLogsArrayList.get(index);
            itemViewBinding.setCrashLog(crashLog);

            ViewGroup.MarginLayoutParams marginLayoutParams = new ViewGroup.MarginLayoutParams(itemViewBinding.getRoot().getLayoutParams());
            marginLayoutParams.topMargin = Utils.dpToPx(context, index > 0 ? 2 : 0);
            itemViewBinding.getRoot().setLayoutParams(marginLayoutParams);

            itemViewBinding.getRoot().setOnClickListener(v -> {
                TransitionManager.beginDelayedTransition(
                        (ViewGroup) v.getRootView(),
                        new TransitionSet()
                                .addTransition(new ChangeBounds())
                                .addTransition(new Fade(crashLog.isSelected().get() ? Fade.OUT : Fade.IN).setStartDelay(90))
                                .setDuration(220)
                                .setInterpolator(new AccelerateDecelerateInterpolator())
                );
                crashLog.setSelected(!crashLog.isSelected().get());
            });

            ArrayList<CrashLogItemOption> crashLogItemOptions = new ArrayList<>();
            crashLogItemOptions.add(new CrashLogItemOption(R.drawable.ic_read_full_log, context.getString(R.string.crash_log_option_read_full_record_label), v -> {
                BottomSheetDialog bsd = new BottomSheetDialog(context);
                CrashLogViewerLayoutBinding dialogViewBinding = CrashLogViewerLayoutBinding.inflate(LayoutInflater.from(context));
                dialogViewBinding.setCrashLog(crashLog);
                bsd.setContentView(dialogViewBinding.getRoot());
                bsd.show();
            }));
            crashLogItemOptions.add(new CrashLogItemOption(R.drawable.ic_copy, context.getString(R.string.crash_log_option_copy_record_label), v -> Utils.copyToClipboard(context, crashLog.getTitle(), crashLog.getBody())));
            crashLogItemOptions.add(new CrashLogItemOption(R.drawable.ic_delete, context.getString(R.string.crash_log_option_remove_record_label), v -> {
                CrashLogsDatabaseHandler logsDatabaseHandler = new CrashLogsDatabaseHandler(context);
                logsDatabaseHandler.setOnLogItemTransactionListener(new OnCrashLogItemTransactionListener()
                {
                    @Override
                    public void onCrashLogItemAdded()
                    {
                    }

                    @Override
                    public void onCrashLogItemDeleted(CrashLog crashLog)
                    {
                        notifyItemRemoved(index);
                    }
                });
                new MaterialAlertDialogBuilder(context)
                        .setTitle("Eliminar registro")
                        .setMessage("¿Está seguro de que desea eliminar este registro de error? Si continúa, el registro seleccionado se eliminará permanentemente")
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> logsDatabaseHandler.deleteLog(crashLog))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }));

            itemViewBinding.crashLogOptionsRecycler.setAdapter(new CrashLogItemOptionAdapter(context, crashLogItemOptions));
            itemViewBinding.executePendingBindings();
        }
    }
}