package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Calendar {
    private Map<LocalDate, DailyRecord> records;

    public Calendar() {
        this.records = new HashMap<>();
    }

    public void addDailyRecord(DailyRecord record) {
        if (record != null && record.getDate() != null) {
            records.put(record.getDate(), record);
        }
    }

    public DailyRecord getRecordByDate(LocalDate date) {
        return records.get(date);
    }

    public DailyRecord getOrCreateRecord(LocalDate date) {
        return records.computeIfAbsent(date, DailyRecord::new);
    }

    public List<DailyRecord> getAllRecords() {
        return new ArrayList<>(records.values());
    }

    public int getCurrentStreak() {
        int streak = 0;
        LocalDate date = LocalDate.now();

        DailyRecord todayRecord = records.get(date);
        if (todayRecord == null || !todayRecord.isGoalCompleted()) {
            date = date.minusDays(1);
        }

        while (true) {
            DailyRecord record = records.get(date);
            if (record != null && record.isGoalCompleted()) {
                streak++;
                date = date.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }
}