package com.example.habittracker.adapters;


import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.habittracker.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarAdapter extends BaseAdapter {

    private Context context;
    private List<Date> dates;
    private List<Boolean> completions;
    private Calendar calendar;

    public CalendarAdapter(Context context) {
        this.context = context;
        this.dates = new ArrayList<>();
        this.completions = new ArrayList<>();
        this.calendar = Calendar.getInstance();
        generateCalendar();
    }

    private void generateCalendar() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Добавляем пустые дни в начале
        for (int i = 1; i < firstDayOfWeek; i++) {
            dates.add(null);
            completions.add(false);
        }

        // Добавляем дни месяца
        for (int i = 1; i <= daysInMonth; i++) {
            cal.set(Calendar.DAY_OF_MONTH, i);
            dates.add(cal.getTime());
            completions.add(false); // По умолчанию не выполнено
        }
    }

    public void setCompletionForDate(Date date, boolean completed) {
        for (int i = 0; i < dates.size(); i++) {
            if (dates.get(i) != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                if (sdf.format(dates.get(i)).equals(sdf.format(date))) {
                    completions.set(i, completed);
                    break;
                }
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return dates.size();
    }

    @Override
    public Object getItem(int position) {
        return dates.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_calendar_day, parent, false);
        }

        TextView tvDay = convertView.findViewById(R.id.tvDay);
        View indicator = convertView.findViewById(R.id.completionIndicator);

        Date date = dates.get(position);
        boolean completed = completions.get(position);

        if (date == null) {
            tvDay.setText("");
            indicator.setVisibility(View.INVISIBLE);
        } else {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            tvDay.setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));

            if (completed) {
                indicator.setVisibility(View.VISIBLE);
                indicator.setBackgroundColor(Color.GREEN);
            } else {
                indicator.setVisibility(View.INVISIBLE);
            }

            // Выделяем сегодняшний день
            Calendar today = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            if (sdf.format(date).equals(sdf.format(today.getTime()))) {
                tvDay.setBackgroundResource(R.drawable.bg_today);
            } else {
                tvDay.setBackgroundResource(R.drawable.bg_calendar_day);
            }
        }

        return convertView;
    }
}
