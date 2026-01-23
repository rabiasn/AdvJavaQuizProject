package com.quizsystem;

import com.google.gson.*;
import java.io.*;
import java.lang.reflect.Type;

public class FileHandler {

    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(IQuestion.class, new InterfaceAdapter<IQuestion>())
            .registerTypeAdapter(IAnswer.class, new InterfaceAdapter<IAnswer>())
            .setPrettyPrinting()
            .create();

    public static <T> void saveQuiz(IQuiz<T> quiz, String filename) {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(quiz, writer);
            System.out.println("Quiz saved to " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static <T> IQuiz<T> loadQuiz(String filename, Class<T> type) {
        try (Reader reader = new FileReader(filename)) {
            // We need to tell Gson we are loading a Quiz<T>
            Type quizType = com.google.gson.reflect.TypeToken.getParameterized(Quiz.class, type).getType();
            return gson.fromJson(reader, quizType);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static class InterfaceAdapter<T> implements JsonSerializer<T>, JsonDeserializer<T> {
        @Override
        public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("type", src.getClass().getName());
            jsonObject.add("data", context.serialize(src, src.getClass()));
            return jsonObject;
        }

        @Override
        public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {

            if (json.isJsonObject() && json.getAsJsonObject().has("type")) {
                JsonObject jsonObject = json.getAsJsonObject();
                String typeName = jsonObject.get("type").getAsString();
                JsonElement data = jsonObject.get("data");
                try {
                    return context.deserialize(data, Class.forName(typeName));
                } catch (ClassNotFoundException e) {
                    throw new JsonParseException("Unknown class: " + typeName);
                }
            }

            if (typeOfT.equals(IQuestion.class)) {
                return context.deserialize(json, Question.class);
            } else if (typeOfT.equals(IAnswer.class)) {
                return context.deserialize(json, Answer.class);
            }

            throw new JsonParseException("Cannot deserialize " + typeOfT);
        }
    }
}
