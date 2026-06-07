package com.example.lingoflow.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.lingoflow.model.Word;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "lingoflow.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    private static final String TABLE_WORDS = "words";
    private static final String TABLE_PROGRESS = "progress";

    // Words Columns
    private static final String COL_ID = "id";
    private static final String COL_WORD = "word";
    private static final String COL_TRANSLATION = "translation";
    private static final String COL_PRONUNCIATION = "pronunciation";
    private static final String COL_CATEGORY = "category";
    private static final String COL_LANGUAGE = "language";
    private static final String COL_IS_LEARNED = "is_learned";
    private static final String COL_TIMES_TESTED = "times_tested";
    private static final String COL_TIMES_CORRECT = "times_correct";

    // Progress Columns
    private static final String COL_KEY = "key_name";
    private static final String COL_VALUE = "key_val";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Words Table
        String createWordsTable = "CREATE TABLE " + TABLE_WORDS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_WORD + " TEXT, " +
                COL_TRANSLATION + " TEXT, " +
                COL_PRONUNCIATION + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_LANGUAGE + " TEXT, " +
                COL_IS_LEARNED + " INTEGER DEFAULT 0, " +
                COL_TIMES_TESTED + " INTEGER DEFAULT 0, " +
                COL_TIMES_CORRECT + " INTEGER DEFAULT 0)";
        db.execSQL(createWordsTable);

        // Create Progress Table
        String createProgressTable = "CREATE TABLE " + TABLE_PROGRESS + " (" +
                COL_KEY + " TEXT PRIMARY KEY, " +
                COL_VALUE + " TEXT)";
        db.execSQL(createProgressTable);

        // Populate initial vocabulary
        prepopulateVocabulary(db);

        // Initialize progress keys
        initializeProgress(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        onCreate(db);
    }

    private void initializeProgress(SQLiteDatabase db) {
        insertProgressKey(db, "current_language", "Spanish");
        insertProgressKey(db, "daily_streak", "0");
        insertProgressKey(db, "last_active_date", "");
        insertProgressKey(db, "total_score", "0");
    }

    private void insertProgressKey(SQLiteDatabase db, String key, String value) {
        ContentValues cv = new ContentValues();
        cv.put(COL_KEY, key);
        cv.put(COL_VALUE, value);
        db.insert(TABLE_PROGRESS, null, cv);
    }

    private void prepopulateVocabulary(SQLiteDatabase db) {
        // --- SPANISH VOCABULARY ---
        // Vocabulary
        insertWord(db, "Manzana", "Apple", "mahn-zah-nah", "Vocabulary", "Spanish");
        insertWord(db, "Libro", "Book", "lee-broh", "Vocabulary", "Spanish");
        insertWord(db, "Perro", "Dog", "pehr-roh", "Vocabulary", "Spanish");
        insertWord(db, "Gato", "Cat", "gah-toh", "Vocabulary", "Spanish");
        insertWord(db, "Agua", "Water", "ah-gwah", "Vocabulary", "Spanish");
        insertWord(db, "Sol", "Sun", "sohl", "Vocabulary", "Spanish");
        insertWord(db, "Luna", "Moon", "loo-nah", "Vocabulary", "Spanish");
        insertWord(db, "Casa", "House", "kah-sah", "Vocabulary", "Spanish");

        // Phrases
        insertWord(db, "Hola, ¿cómo estás?", "Hello, how are you?", "oh-lah ko-moh es-tahs", "Phrases", "Spanish");
        insertWord(db, "Buenos días", "Good morning", "bweh-nohs dee-ahs", "Phrases", "Spanish");
        insertWord(db, "Muchas gracias", "Thank you very much", "moo-chahs grah-syahs", "Phrases", "Spanish");
        insertWord(db, "Por favor", "Please", "por fah-vor", "Phrases", "Spanish");
        insertWord(db, "¿Dónde está el baño?", "Where is the bathroom?", "dohn-deh es-tah el bah-nyoh", "Phrases", "Spanish");
        insertWord(db, "Adiós y buena suerte", "Goodbye and good luck", "ah-dyohs ee bweh-nah swer-teh", "Phrases", "Spanish");

        // Grammar
        insertWord(db, "El gato negro", "The black cat (Noun-Adjective agreement)", "el gah-toh neh-groh", "Grammar", "Spanish");
        insertWord(db, "Yo tengo un libro", "I have a book (Tener conjugation)", "yo tehn-go oon lee-broh", "Grammar", "Spanish");
        insertWord(db, "Tú eres inteligente", "You are intelligent (Ser conjugation)", "too eh-rehs een-teh-lee-hen-teh", "Grammar", "Spanish");
        insertWord(db, "Nosotros comemos", "We eat (Comer present tense)", "noh-soh-trohs koh-meh-mohs", "Grammar", "Spanish");

        // Travel
        insertWord(db, "Aeropuerto", "Airport", "ah-eh-roh-pwer-toh", "Travel", "Spanish");
        insertWord(db, "Pasaporte", "Passport", "pah-sah-por-teh", "Travel", "Spanish");
        insertWord(db, "Boleto de viaje", "Travel ticket", "boh-leh-toh deh vyah-heh", "Travel", "Spanish");
        insertWord(db, "¿Cuánto cuesta esto?", "How much does this cost?", "kwan-toh kwes-tah es-toh", "Travel", "Spanish");
        insertWord(db, "Quiero un taxi", "I want a taxi", "kyeh-roh oon tahk-see", "Travel", "Spanish");


        // --- FRENCH VOCABULARY ---
        // Vocabulary
        insertWord(db, "Pomme", "Apple", "puhm", "Vocabulary", "French");
        insertWord(db, "Livre", "Book", "leevr", "Vocabulary", "French");
        insertWord(db, "Chien", "Dog", "shee-an", "Vocabulary", "French");
        insertWord(db, "Chat", "Cat", "shah", "Vocabulary", "French");
        insertWord(db, "Eau", "Water", "oh", "Vocabulary", "French");
        insertWord(db, "Soleil", "Sun", "so-ley", "Vocabulary", "French");
        insertWord(db, "Lune", "Moon", "luyn", "Vocabulary", "French");
        insertWord(db, "Maison", "House", "may-zohn", "Vocabulary", "French");

        // Phrases
        insertWord(db, "Bonjour, comment ça va?", "Hello, how is it going?", "bohn-zhoor koh-mahn sah vah", "Phrases", "French");
        insertWord(db, "Merci beaucoup", "Thank you very much", "mair-see boh-koo", "Phrases", "French");
        insertWord(db, "S'il vous plaît", "Please", "seel voo pleh", "Phrases", "French");
        insertWord(db, "Où sont les toilettes?", "Where are the restrooms?", "oo sohn ley twah-let", "Phrases", "French");
        insertWord(db, "Au revoir et bonne chance", "Goodbye and good luck", "oh ruh-vwahr ay buhn shahns", "Phrases", "French");

        // Grammar
        insertWord(db, "Le chat noir", "The black cat (Adjective positioning)", "luh shah nwahr", "Grammar", "French");
        insertWord(db, "J'ai un livre", "I have a book (Avoir conjugation)", "zhey un leevr", "Grammar", "French");
        insertWord(db, "Tu es intelligent", "You are intelligent (Être conjugation)", "too ay ahn-teh-lee-zhahn", "Grammar", "French");
        insertWord(db, "Nous mangeons", "We eat (Manger present tense)", "noo mahn-zhohn", "Grammar", "French");

        // Travel
        insertWord(db, "Aéroport", "Airport", "ah-ey-roh-por", "Travel", "French");
        insertWord(db, "Passeport", "Passport", "pahs-por", "Travel", "French");
        insertWord(db, "Billet de train", "Train ticket", "bee-yeh duh tran", "Travel", "French");
        insertWord(db, "Combien ça coûte?", "How much does it cost?", "kohn-bee-an sah koot", "Travel", "French");
        insertWord(db, "Je voudrais un taxi", "I would like a taxi", "zhuh voo-dreh un tahk-see", "Travel", "French");


        // --- GERMAN VOCABULARY ---
        // Vocabulary
        insertWord(db, "Apfel", "Apple", "up-fel", "Vocabulary", "German");
        insertWord(db, "Buch", "Book", "bookh", "Vocabulary", "German");
        insertWord(db, "Hund", "Dog", "hoont", "Vocabulary", "German");
        insertWord(db, "Katze", "Cat", "kaht-tseh", "Vocabulary", "German");
        insertWord(db, "Wasser", "Water", "vahs-ser", "Vocabulary", "German");
        insertWord(db, "Sonne", "Sun", "zohn-neh", "Vocabulary", "German");
        insertWord(db, "Mond", "Moon", "mohnt", "Vocabulary", "German");
        insertWord(db, "Haus", "House", "hows", "Vocabulary", "German");

        // Phrases
        insertWord(db, "Hallo, wie geht es dir?", "Hello, how are you?", "hah-loh vee geyt es deer", "Phrases", "German");
        insertWord(db, "Vielen Dank", "Thank you very much", "fee-len dank", "Phrases", "German");
        insertWord(db, "Bitte schön", "Please / You're welcome", "bit-teh shuhn", "Phrases", "German");
        insertWord(db, "Wo ist die Toilette?", "Where is the toilet?", "voh ist dee twah-let-teh", "Phrases", "German");
        insertWord(db, "Auf Wiedersehen und viel Glück", "Goodbye and good luck", "owf vee-der-zey-en oond feel glewk", "Phrases", "German");

        // Grammar
        insertWord(db, "Die schwarze Katze", "The black cat (Noun gender & declension)", "dee shvahr-tseh kaht-tseh", "Grammar", "German");
        insertWord(db, "Ich habe ein Buch", "Ich habe ein Buch (Haben conjugation)", "ikh hah-beh ayn bookh", "Grammar", "German");
        insertWord(db, "Du bist klug", "You are smart (Sein conjugation)", "doo bist kloog", "Grammar", "German");
        insertWord(db, "Wir essen", "We eat (Essen present tense)", "veer es-sen", "Grammar", "German");

        // Travel
        insertWord(db, "Flughafen", "Airport", "floog-hah-fen", "Travel", "German");
        insertWord(db, "Reisepass", "Passport", "ry-zeh-pahs", "Travel", "German");
        insertWord(db, "Fahrkarte", "Ticket", "fahr-kahr-teh", "Travel", "German");
        insertWord(db, "Wie viel kostet das?", "How much does this cost?", "vee feel kohs-tet dahs", "Travel", "German");
        insertWord(db, "Ich brauche ein Taxi", "I need a taxi", "ikh brow-kheh ayn tahk-see", "Travel", "German");
    }

    private void insertWord(SQLiteDatabase db, String word, String translation, String pronunciation, String category, String language) {
        ContentValues cv = new ContentValues();
        cv.put(COL_WORD, word);
        cv.put(COL_TRANSLATION, translation);
        cv.put(COL_PRONUNCIATION, pronunciation);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_LANGUAGE, language);
        cv.put(COL_IS_LEARNED, 0);
        cv.put(COL_TIMES_TESTED, 0);
        cv.put(COL_TIMES_CORRECT, 0);
        db.insert(TABLE_WORDS, null, cv);
    }

    // Public Database Query APIs

    public List<Word> getWords(String language, String category) {
        List<Word> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_WORDS + " WHERE " + COL_LANGUAGE + "=? AND " + COL_CATEGORY + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{language, category});

        if (cursor.moveToFirst()) {
            do {
                Word word = new Word(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANSLATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PRONUNCIATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LANGUAGE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_LEARNED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TIMES_TESTED)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TIMES_CORRECT))
                );
                list.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Word> getRandomWordsForQuiz(String language, String category, int limit) {
        List<Word> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_WORDS + " WHERE " + COL_LANGUAGE + "=? AND " + COL_CATEGORY + "=? ORDER BY RANDOM() LIMIT " + limit;
        Cursor cursor = db.rawQuery(query, new String[]{language, category});

        if (cursor.moveToFirst()) {
            do {
                Word word = new Word(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_WORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANSLATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PRONUNCIATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LANGUAGE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_LEARNED)) == 1,
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TIMES_TESTED)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TIMES_CORRECT))
                );
                list.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void updateWordLearnedStatus(int id, boolean isLearned) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_IS_LEARNED, isLearned ? 1 : 0);
        db.update(TABLE_WORDS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateQuizResults(int id, boolean isCorrect) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Get existing details
        Cursor cursor = db.rawQuery("SELECT " + COL_TIMES_TESTED + ", " + COL_TIMES_CORRECT + " FROM " + TABLE_WORDS + " WHERE " + COL_ID + "=?", new String[]{String.valueOf(id)});
        int tested = 0;
        int correct = 0;
        if (cursor.moveToFirst()) {
            tested = cursor.getInt(0);
            correct = cursor.getInt(1);
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put(COL_TIMES_TESTED, tested + 1);
        if (isCorrect) {
            cv.put(COL_TIMES_CORRECT, correct + 1);
            cv.put(COL_IS_LEARNED, 1); // Automatically mark as learned if correct in quiz
        }
        db.update(TABLE_WORDS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Progress Helper APIs

    public String getProgress(String key) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_VALUE + " FROM " + TABLE_PROGRESS + " WHERE " + COL_KEY + "=?", new String[]{key});
        String val = "";
        if (cursor.moveToFirst()) {
            val = cursor.getString(0);
        }
        cursor.close();
        return val;
    }

    public void updateProgress(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_VALUE, value);
        int rows = db.update(TABLE_PROGRESS, cv, COL_KEY + "=?", new String[]{key});
        if (rows == 0) {
            cv.put(COL_KEY, key);
            db.insert(TABLE_PROGRESS, null, cv);
        }
    }

    // High level stats

    public int getTotalWordsCount(String language) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORDS + " WHERE " + COL_LANGUAGE + "=?", new String[]{language});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getLearnedWordsCount(String language) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORDS + " WHERE " + COL_LANGUAGE + "=? AND " + COL_IS_LEARNED + "=1", new String[]{language});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public int getAccuracyRate(String language) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_TIMES_TESTED + "), SUM(" + COL_TIMES_CORRECT + ") FROM " + TABLE_WORDS + " WHERE " + COL_LANGUAGE + "=?", new String[]{language});
        int totalTested = 0;
        int totalCorrect = 0;
        if (cursor.moveToFirst()) {
            totalTested = cursor.getInt(0);
            totalCorrect = cursor.getInt(1);
        }
        cursor.close();

        if (totalTested == 0) return 0;
        return (int) (((double) totalCorrect / totalTested) * 100);
    }

    public List<Integer> getLearnedWordIds() {
        List<Integer> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE_WORDS + " WHERE " + COL_IS_LEARNED + "=1", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void restoreLearnedWords(List<Integer> ids) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Reset all words learned status to 0
            ContentValues cvReset = new ContentValues();
            cvReset.put(COL_IS_LEARNED, 0);
            db.update(TABLE_WORDS, cvReset, null, null);

            // Mark matching words as learned
            if (ids != null && !ids.isEmpty()) {
                ContentValues cvLearn = new ContentValues();
                cvLearn.put(COL_IS_LEARNED, 1);
                for (Integer id : ids) {
                    db.update(TABLE_WORDS, cvLearn, COL_ID + "=?", new String[]{String.valueOf(id)});
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
