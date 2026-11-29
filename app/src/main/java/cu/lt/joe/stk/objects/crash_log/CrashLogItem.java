package cu.lt.joe.stk.objects.crash_log;

import androidx.annotation.Nullable;
import java.util.Objects;

public class CrashLogItem extends CrashLogItemCommon
{
    private final long ID;
    private final String body, shortenedBody, formattedDate, formattedTime;
    private boolean isSelected = false;

    public CrashLogItem(long ID, String title, String body, String formattedDate, String formattedTime)
    {
        super(title);
        this.ID = ID;
        this.body = body;
        shortenedBody = body != null ? body.split("\n", 2)[0] + "..." : "";
        this.formattedDate = formattedDate;
        this.formattedTime = formattedTime;
    }

    public long getID()
    {
        return ID;
    }

    public String getBody()
    {
        return body;
    }

    public String getShortenedBody()
    {
        return shortenedBody;
    }

    public String getFormattedDate()
    {
        return formattedDate;
    }

    public String getFormattedTime()
    {
        return formattedTime;
    }

    public boolean isSelected()
    {
        return isSelected;
    }

    public void setSelected(boolean isSelected)
    {
        this.isSelected = isSelected;
    }

    @Override
    public boolean equals(@Nullable Object obj)
    {
        return this == obj || (obj != null && getClass() == obj.getClass() && ((CrashLogItem) obj).getID() == ID);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(ID);
    }
}