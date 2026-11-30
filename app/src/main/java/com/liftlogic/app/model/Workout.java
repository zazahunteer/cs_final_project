package com.liftlogic.app.model;

import java.util.ArrayList;

public class Workout {

    private String key;
    private String title;
    private long date;
    private ArrayList<SetEntry> sets = new ArrayList<>();

    public Workout() {
    }

    public Workout(String key, String title, long date, ArrayList<SetEntry> sets) {
        setKey(key);
        setTitle(title);
        setDate(date);
        setSets(sets);
    }

    public ArrayList<SetEntry> findSets(String exerciseId) {
        ArrayList<SetEntry> result = new ArrayList<>();
        for (SetEntry set : sets) {
            if (set.getExerciseId().equals(exerciseId)) {
                result.add(set);
            }
        }
        return result;
    }

    public double findBestWeight(String exerciseId) {
        double best = 0;
        for (SetEntry set : findSets(exerciseId)) {
            if (set.getWeight() > best) {
                best = set.getWeight();
            }
        }
        return best;
    }

    public int findBestReps(String exerciseId) {
        int best = 0;
        for (SetEntry set : findSets(exerciseId)) {
            if (set.getReps() > best) {
                best = set.getReps();
            }
        }
        return best;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            title = "Workout";
        }
        this.title = title;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        if (date < 0) {
            date = 0;
        }
        this.date = date;
    }

    public ArrayList<SetEntry> getSets() {
        return sets;
    }

    public void setSets(ArrayList<SetEntry> sets) {
        if (sets == null) {
            sets = new ArrayList<>();
        }
        this.sets = sets;
    }

    @Override
    public String toString() {
        return title + ", sets: " + sets.size();
    }
}
