package com.liftlogic.app.model;

import java.util.ArrayList;

/**
 * One finished workout: a title, a date and the sets that were done.
 * The key is the name of the workout in Firebase, made by push().
 *
 */
public class Workout {

    private String key;
    private String title;
    private long date;
    private ArrayList<SetEntry> sets = new ArrayList<>();

    /** Firebase needs an empty constructor. */
    public Workout() {
    }

    public Workout(String key, String title, long date, ArrayList<SetEntry> sets) {
        setKey(key);
        setTitle(title);
        setDate(date);
        setSets(sets);
    }

    /** Returns only the sets of one exercise. */
    public ArrayList<SetEntry> findSets(String exerciseId) {
        ArrayList<SetEntry> result = new ArrayList<>();
        for (SetEntry set : sets) {
            if (set.getExerciseId().equals(exerciseId)) {
                result.add(set);
            }
        }
        return result;
    }

    /** Returns the biggest weight of one exercise, or 0 if it was not done. */
    public double findBestWeight(String exerciseId) {
        double best = 0;
        for (SetEntry set : findSets(exerciseId)) {
            if (set.getWeight() > best) {
                best = set.getWeight();
            }
        }
        return best;
    }

    public String getKey() {
        return key;
    }

    /** The key is null until Firebase gives one, so null is allowed here. */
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

    /** The date is saved as milliseconds, like System.currentTimeMillis(). */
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
        return title + " (" + sets.size() + " sets)";
    }
}
