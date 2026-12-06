package cu.lt.joe.stk.adapters.crash_log;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.shape.ShapeAppearanceModel;
import java.util.ArrayList;
import cu.lt.joe.stk.R;
import cu.lt.joe.stk.databases.CrashLogsDatabaseHandler;
import cu.lt.joe.stk.databinding.CrashLogDateHeaderLayoutBinding;
import cu.lt.joe.stk.databinding.CrashLogListItemLayoutBinding;
import cu.lt.joe.stk.databinding.CrashLogViewerLayoutBinding;
import cu.lt.joe.stk.interfaces.OnCrashLogItemTransactionListener;
import cu.lt.joe.stk.objects.crash_log.CrashLogDateHeader;
import cu.lt.joe.stk.objects.crash_log.CrashLogItem;
import cu.lt.joe.stk.objects.crash_log.CrashLogItemCommon;
import cu.lt.joe.stk.objects.crash_log.CrashLogItemOption;
import cu.lt.joe.stk.utils.Utils;

public class CrashLogsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>
{
    private final Context context;
    private final ArrayList<CrashLogItemCommon> crashLogsWithDates;

    public CrashLogsAdapter(Context context, ArrayList<CrashLogItemCommon> crashLogsWithDates)
    {
        this.context = context;
        this.crashLogsWithDates = crashLogsWithDates;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        return viewType == 0
                ? new CrashLogDateHeaderViewHolder(CrashLogDateHeaderLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
                : new CrashLogItemViewHolder(CrashLogListItemLayoutBinding.inflate(LayoutInflater.from(context), parent, false));
    }

    @Override
    public int getItemViewType(int position)
    {
        return crashLogsWithDates.get(position) instanceof CrashLogItem ? 1 : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position)
    {
        CrashLogItemCommon currentItem = crashLogsWithDates.get(position);
        if (currentItem instanceof CrashLogItem)
        {
            boolean isFirstCrashLog = position > 0 && crashLogsWithDates.get(position - 1) instanceof CrashLogDateHeader,
                    isLastCrashLog = position == getItemCount() - 1 || crashLogsWithDates.get(position + 1) instanceof CrashLogDateHeader;
            ((CrashLogItemViewHolder) holder).bindCrashLogAt(position, isFirstCrashLog, isLastCrashLog);
        }
        else if (currentItem instanceof CrashLogDateHeader)
            ((CrashLogDateHeaderViewHolder) holder).bindCrashLogHeaderAt(position);
    }

    @Override
    public int getItemCount()
    {
        return crashLogsWithDates.size();
    }

    private class CrashLogDateHeaderViewHolder extends RecyclerView.ViewHolder
    {
        private final CrashLogDateHeaderLayoutBinding itemViewBinding;

        public CrashLogDateHeaderViewHolder(CrashLogDateHeaderLayoutBinding itemViewBinding)
        {
            super(itemViewBinding.getRoot());
            this.itemViewBinding = itemViewBinding;
        }

        public void bindCrashLogHeaderAt(int position)
        {
            CrashLogDateHeader dateHeader = (CrashLogDateHeader) crashLogsWithDates.get(position);
            ViewGroup.MarginLayoutParams marginLayoutParams = new ViewGroup.MarginLayoutParams(itemViewBinding.getRoot().getLayoutParams());
            marginLayoutParams.topMargin = Utils.dpToPx(context, 8);
            marginLayoutParams.setMarginStart(Utils.dpToPx(context, 8));
            marginLayoutParams.setMarginEnd(Utils.dpToPx(context, 8));
            itemViewBinding.getRoot().setLayoutParams(marginLayoutParams);

            itemViewBinding.setCrashLogHeader(dateHeader);
            itemViewBinding.executePendingBindings();
        }
    }

    private class CrashLogItemViewHolder extends RecyclerView.ViewHolder
    {
        private final CrashLogListItemLayoutBinding itemViewBinding;
        private final ShapeAppearanceModel baseCardShapeAppearanceModel, firstCardShapeAppearanceModel, lastCardShapeAppearanceModel, singleCardShapeAppearanceModel;
        private ValueAnimator sizeAnimator;

        public CrashLogItemViewHolder(CrashLogListItemLayoutBinding itemViewBinding)
        {
            super(itemViewBinding.getRoot());
            this.itemViewBinding = itemViewBinding;

            int normalCardRadius = Utils.dpToPx(context, 1),
                    outerCardRadius = Utils.dpToPx(context, 12);

            baseCardShapeAppearanceModel = itemViewBinding.crashLogItemContainerCard.getShapeAppearanceModel();
            firstCardShapeAppearanceModel = baseCardShapeAppearanceModel.toBuilder()
                    .setTopLeftCornerSize(outerCardRadius).setTopRightCornerSize(outerCardRadius)
                    .setBottomLeftCornerSize(normalCardRadius).setBottomRightCornerSize(normalCardRadius)
                    .build();
            lastCardShapeAppearanceModel = baseCardShapeAppearanceModel.toBuilder()
                    .setTopLeftCornerSize(normalCardRadius).setTopRightCornerSize(normalCardRadius)
                    .setBottomLeftCornerSize(outerCardRadius).setBottomRightCornerSize(outerCardRadius)
                    .build();
            singleCardShapeAppearanceModel = baseCardShapeAppearanceModel.toBuilder()
                    .setTopLeftCornerSize(outerCardRadius).setTopRightCornerSize(outerCardRadius)
                    .setBottomLeftCornerSize(outerCardRadius).setBottomRightCornerSize(outerCardRadius)
                    .build();
        }

        public void bindCrashLogAt(int position, boolean isFirst, boolean isLast)
        {
            CrashLogItem crashLog = (CrashLogItem) crashLogsWithDates.get(position);
            itemViewBinding.setCrashLog(crashLog);

            itemViewBinding.crashLogItemContainerCard.setShapeAppearanceModel(
                    isFirst && isLast ? singleCardShapeAppearanceModel
                            : isFirst ? firstCardShapeAppearanceModel
                            : isLast ? lastCardShapeAppearanceModel
                            : baseCardShapeAppearanceModel);

            ViewGroup.MarginLayoutParams marginLayoutParams = new ViewGroup.MarginLayoutParams(itemViewBinding.getRoot().getLayoutParams());
            marginLayoutParams.topMargin = Utils.dpToPx(context, !isFirst ? 2 : 8);
            marginLayoutParams.bottomMargin = Utils.dpToPx(context, position == getItemCount() - 1 ? 8 : 0);
            itemViewBinding.getRoot().setLayoutParams(marginLayoutParams);

            itemViewBinding.crashLogItemContainerCard.setOnClickListener(v -> {
                crashLog.setSelected(!crashLog.isSelected());
                updateSize(crashLog.isSelected(), true);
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
                    public void onCrashLogItemDeleted(CrashLogItem crashLog)
                    {
                        int actualIndex = crashLogsWithDates.indexOf(crashLog);
                        if (actualIndex != -1)
                        {
                            crashLogsWithDates.remove(actualIndex);
                            notifyItemRemoved(actualIndex);
                            int previousIndex = actualIndex - 1;
                            if (isFirst && isLast)
                            {
                                crashLogsWithDates.remove(previousIndex);
                                notifyItemRemoved(previousIndex);
                                if (!crashLogsWithDates.isEmpty() && previousIndex > 0)
                                    notifyItemChanged(previousIndex - 1);
                            }
                            else if (isLast)
                                notifyItemChanged(previousIndex);
                            else if (isFirst)
                                notifyItemChanged(actualIndex);
                        }
                    }
                });
                new MaterialAlertDialogBuilder(context)
                        .setTitle(R.string.crash_log_option_remove_record_label)
                        .setMessage(R.string.crash_log_removal_dialog_message)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> logsDatabaseHandler.deleteLog(crashLog))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }));

            itemViewBinding.crashLogOptionsRecycler.setAdapter(new CrashLogItemOptionsAdapter(context, crashLogItemOptions));
            updateSize(crashLog.isSelected(), false);
            itemViewBinding.executePendingBindings();
        }

        private void updateSize(boolean isSelected, boolean shouldPerformAnimation)
        {
            final int ANIMATION_DURATION = 200;
            final AccelerateDecelerateInterpolator interpolator = new AccelerateDecelerateInterpolator();
            final View container = itemViewBinding.crashLogOptionsLayout;
            final ViewGroup.LayoutParams containerLayoutParams = container.getLayoutParams();

            if (sizeAnimator != null) sizeAnimator.cancel();
            container.animate().cancel();

            if (!shouldPerformAnimation)
            {
                container.setVisibility(isSelected ? View.VISIBLE : View.GONE);
                container.setAlpha(isSelected ? 1f : 0f);
                containerLayoutParams.height = isSelected ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
                container.requestLayout();
            }
            else
            {
                if (isSelected)
                {
                    container.setVisibility(View.VISIBLE);
                    container.setAlpha(0f);

                    int width = container.getWidth() > 0 ? container.getWidth() : itemViewBinding.crashLogItemContainerCard.getWidth();
                    container.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                    int targetHeight = container.getMeasuredHeight();

                    containerLayoutParams.height = 0;
                    container.requestLayout();

                    sizeAnimator = ValueAnimator.ofInt(0, targetHeight).setDuration(ANIMATION_DURATION);
                }
                else
                    sizeAnimator = ValueAnimator.ofInt(container.getHeight(), 0).setDuration(ANIMATION_DURATION);

                sizeAnimator.addUpdateListener(listener ->
                {
                    containerLayoutParams.height = (int) listener.getAnimatedValue();
                    container.requestLayout();
                });
                sizeAnimator.addListener(new AnimatorListenerAdapter()
                {
                    @Override
                    public void onAnimationEnd(Animator animation)
                    {
                        if (!isSelected)
                            container.setVisibility(View.GONE);
                        containerLayoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        container.requestLayout();
                    }
                });
                sizeAnimator.setInterpolator(interpolator);
                sizeAnimator.start();
                container.animate().alpha(isSelected ? 1f : 0f).setDuration(ANIMATION_DURATION)
                        .setInterpolator(interpolator)
                        .start();
            }
        }
    }
}