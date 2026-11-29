package cu.lt.joe.stk.objects.crash_log;

import java.util.ArrayList;

public class CrashLogsByDate
{
    private final String formattedDate;
    private final ArrayList<CrashLogItem> crashLogs;

    public CrashLogsByDate(String formattedDate, ArrayList<CrashLogItem> crashLogs)
    {
        this.formattedDate = formattedDate;
        this.crashLogs = crashLogs;
    }

    public String getFormattedDate()
    {
        return formattedDate;
    }

    public ArrayList<CrashLogItem> getCrashLogs()
    {
        return crashLogs;
    }
}