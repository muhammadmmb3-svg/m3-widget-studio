package widgets.clocks;
import com.pulsem3.widgets.R;
import com.pulsem3.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

/** Pushes the layout once; the clock views then tick by themselves. */
public abstract class BaseClock extends AppWidgetProvider {
    protected abstract int layout();

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, new RemoteViews(c.getPackageName(), layout()));
    }
}
