package com.example.playlist;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    DBHelper dbHelper;
    SQLiteDatabase db;
    ListView lv;
    Button btnAddSong;
    EditText etTitle, etArtist, etYear, etDuration;
    TextView tvSongCount, tvSumDuration, headerTitle, headerArtist, headerYear, headerDuration;
    String orderBy = "title";
    boolean orderAsc = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        lv = findViewById(R.id.playlist);
        btnAddSong = findViewById(R.id.addSong);

        etTitle = findViewById(R.id.etTitle);
        etArtist = findViewById(R.id.etArtist);
        etYear = findViewById(R.id.etYear);
        etDuration = findViewById(R.id.etDuration);

        tvSongCount = findViewById(R.id.songCount);
        tvSumDuration = findViewById(R.id.sumDuration);

        headerTitle = findViewById(R.id.headerTitle);
        headerArtist = findViewById(R.id.headerArtist);
        headerYear = findViewById(R.id.headerYear);
        headerDuration = findViewById(R.id.headerDuration);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        btnAddSong.setOnClickListener((View view) -> {

            String title = etTitle.getText().toString();
            String artist = etArtist.getText().toString();
            String year = etYear.getText().toString();
            String duration = etDuration.getText().toString();
            if (!title.isEmpty() && !artist.isEmpty() && !year.isEmpty() && !duration.isEmpty()) {

                db.execSQL("INSERT INTO " + DBHelper.TABLE_NAME + "(title, artist, year, duration) VALUES ('" + title + "', '" + artist + "', " + year + ", " + duration + ")");
                displayData();

                etTitle.setText("");
                etArtist.setText("");
                etYear.setText("");
                etDuration.setText("");
            } else {
                Toast.makeText(this, "Поля должны быть заполнены", Toast.LENGTH_SHORT).show();
            }
        });

        headerTitle.setOnClickListener(v -> sortBy("title"));
        headerArtist.setOnClickListener(v -> sortBy("artist"));
        headerYear.setOnClickListener(v -> sortBy("year"));
        headerDuration.setOnClickListener(v -> sortBy("duration"));

        displayData();
    }

    public void displayData() {
        String orderType = orderAsc ? "ASC" : "DESC";
        Cursor c = db.rawQuery("SELECT _id, title, artist, year, (duration / 60) || ':' || printf('%02d', duration % 60) AS duration FROM " + dbHelper.TABLE_NAME + " ORDER BY " + orderBy + " " + orderType, null);
        String[] table_columns = {"title", "artist", "year", "duration"};
        int[] views = {R.id.title, R.id.artist, R.id.year, R.id.duration};
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(this, R.layout.item, c, table_columns, views, 0);
        lv.setAdapter(adapter);

        Cursor songCount = db.rawQuery("SELECT Count(*) FROM " + dbHelper.TABLE_NAME, null);
        songCount.moveToFirst();
        tvSongCount.setText(String.valueOf(songCount.getInt(0)));
        songCount.close();

        Cursor sumDuration = db.rawQuery("SELECT SUM(duration) FROM " + dbHelper.TABLE_NAME, null);
        sumDuration.moveToFirst();
        int sum = sumDuration.getInt(0);
        String str = sum / 60 + ":" + sum % 60;
        tvSumDuration.setText(str);
        sumDuration.close();
    }

    public void sortBy(String column) {

        if (orderBy.equals(column)) orderAsc = !orderAsc;
        else {
            orderBy = column;
            orderAsc = true;
        }

        displayData();
    }

    public void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
