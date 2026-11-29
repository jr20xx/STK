package cu.lt.joe.stk.interfaces;

import cu.lt.joe.stk.objects.crash_log.CrashLogItem;

public interface OnCrashLogItemTransactionListener
{
    void onCrashLogItemAdded();

    void onCrashLogItemDeleted(CrashLogItem crashLog);
}
