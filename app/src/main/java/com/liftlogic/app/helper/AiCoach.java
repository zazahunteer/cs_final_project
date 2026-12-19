package com.liftlogic.app.helper;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

/**
 * Sends a question to the Gemini model with Firebase AI Logic.
 * A short summary of the last workouts goes together with the question.
 *
 * The calls follow the guide firebase.google.com/docs/ai-logic/get-started
 */
public class AiCoach {

    /** If Google closes this model, write a new name here. */
    private static final String MODEL_NAME = "gemini-3.5-flash-lite";
    private static final int WORKOUTS_IN_SUMMARY = 3;
    private static final String RULES = "You are a friendly gym coach. "
            + "Answer in the language of the question, in 5 short sentences or less. "
            + "Use plain text without Markdown. Write about a doctor only if the question is about pain or injury.";

    private Context context;
    private GenerativeModelFutures model;

    public AiCoach(Context context) {
        this.context = context;
        // Firebase AI answers only phones that it knows. This provider writes a secret
        // to Logcat, and we add it in the Firebase console (see README.md).
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance());

        GenerativeModel gemini = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel(MODEL_NAME);
        // This class lets us call the model from Java.
        model = GenerativeModelFutures.from(gemini);
    }

    /** The answer comes later, to onSuccess or onFailure of the callback. */
    public void ask(String question, ArrayList<Workout> workouts,
                    FutureCallback<GenerateContentResponse> callback) {
        String text = RULES + "\n\n" + makeSummary(workouts) + "\nQuestion: " + question;
        Content prompt = new Content.Builder().addText(text).build();
        ListenableFuture<GenerateContentResponse> response = model.generateContent(prompt);
        // The main executor runs the callback on the main thread, so it can change the screen.
        Futures.addCallback(response, callback, ContextCompat.getMainExecutor(context));
    }

    /** Writes the last workouts as text. The newest workout is the last in the list. */
    private String makeSummary(ArrayList<Workout> workouts) {
        if (workouts.isEmpty()) {
            return "The user has no workouts yet.";
        }
        ExerciseCatalog catalog = new ExerciseCatalog();
        String summary = "The last workouts of the user:\n";
        int first = Math.max(0, workouts.size() - WORKOUTS_IN_SUMMARY);
        for (int i = first; i < workouts.size(); i++) {
            summary = summary + workouts.get(i).getTitle() + "\n";
            for (SetEntry set : workouts.get(i).getSets()) {
                summary = summary + catalog.findName(set.getExerciseId()) + ": " + set + "\n";
            }
        }
        return summary;
    }
}
