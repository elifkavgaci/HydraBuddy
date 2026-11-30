package model;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class Calendar {
    private ArrayList<DailyRecord> records;
    
    public Calendar() {
        this.records = new ArrayList<>();}

    public void addRecord(DailyRecord record) {
        if (record == null) return;
        
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getDate().equals(record.getDate())) {
                records.set(i, record);
                return;
            }
        }
        records.add(record);
    }

    public DailyRecord getRecord(LocalDate date) {
        for (DailyRecord record : records) {
            if (record.getDate().equals(date)) {
                return record;
            }
        }
        return null;
    }

    public int getLocalStreak(){
        int streak = 0;
        LocalDate checkDate = LocalDate.now();

        DailyRecord todayRecord = getRecord(checkDate);
        if (todayRecord != null && todayRecord.isGoalCompleted()) {
            streak++;
        }

        checkDate = checkDate.minusDays(1);
        while (true) {
            DailyRecord record = getRecord(checkDate);
            if (record != null && record.isGoalCompleted()) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    public double getMonthlyProgress(int month, int year) {
        int completedDays = 0;
        int totalDaysInMonth = YearMonth.of(year, month).lengthOfMonth();

        for (DailyRecord record : records) {
            LocalDate date = record.getDate();
            if (date.getYear() == year && date.getMonthValue() == month && record.isGoalCompleted()) {
                completedDays++;
            }
        }

        return ((double) completedDays / totalDaysInMonth) * 100.0;
    }
    }

