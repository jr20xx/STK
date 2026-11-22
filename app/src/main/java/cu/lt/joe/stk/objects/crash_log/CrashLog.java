package cu.lt.joe.stk.objects.crash_log;

import androidx.databinding.ObservableBoolean;

public class CrashLog
{
    private final long ID;
    private final String title, body, formattedTime;
    private final ObservableBoolean isSelected = new ObservableBoolean(false);

    public CrashLog(long ID, String title, String body, String formattedTime)
    {
        this.ID = ID;
        this.title = title;
        this.body = body;
        this.formattedTime = formattedTime;
    }

    public long getID()
    {
        return ID;
    }

    public String getTitle()
    {
        return title;
    }

    public String getBody()
    {
        return body;
    }

    public String getFormattedTime()
    {
        return formattedTime;
    }

    public ObservableBoolean isSelected()
    {
        return isSelected;
    }

    public void setSelected(boolean isSelected)
    {
        this.isSelected.set(isSelected);
    }
}