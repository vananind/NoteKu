
package com.example.noteku;

import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Color;
import android.app.AlertDialog;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etTitle, etContent;
    Button btnSave;
    ListView listNotes;

    ArrayList<JSONObject> notes;
    ArrayList<String> noteTitles;
    ArrayAdapter<String> adapter;

    SharedPreferences preferences;

    int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSave = findViewById(R.id.btnSave);
        listNotes = findViewById(R.id.listNotes);

        preferences = getSharedPreferences(
                "NoteKuData", MODE_PRIVATE);

        notes = new ArrayList<>();
        noteTitles = new ArrayList<>();

        // Adapter dengan warna tulisan khusus
        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                noteTitles
        ) {
            @Override
            public View getView(int position, View convertView,
                                ViewGroup parent) {

                View view = super.getView(
                        position, convertView, parent);

                TextView text = (TextView) view;

                text.setTextColor(Color.parseColor("#4E382B"));
                text.setTextSize(16);
                text.setPadding(18, 18, 18, 18);

                return view;
            }
        };

        listNotes.setAdapter(adapter);

        loadNotes();

        // Tombol simpan dan update
        btnSave.setOnClickListener(v -> saveNote());

        // Klik catatan untuk mengedit
        listNotes.setOnItemClickListener(
                (parent, view, position, id) -> {

                    try {
                        JSONObject note = notes.get(position);

                        etTitle.setText(note.getString("title"));
                        etContent.setText(note.getString("content"));

                        selectedPosition = position;
                        btnSave.setText("Update Catatan");

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

        // Tekan lama untuk menghapus catatan
        listNotes.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    new AlertDialog.Builder(this)
                            .setTitle("Hapus Catatan")
                            .setMessage("Yakin ingin menghapus catatan ini?")
                            .setPositiveButton("Hapus", (dialog, which) -> {

                                notes.remove(position);
                                saveData();
                                refreshList();
                                clearForm();

                                Toast.makeText(this,
                                        "Catatan berhasil dihapus",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Batal", null)
                            .show();

                    return true;
                });
    }

    // Menyimpan dan memperbarui catatan
    private void saveNote() {

        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this,
                    "Judul dan isi catatan harus diisi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject note = new JSONObject();
            note.put("title", title);
            note.put("content", content);

            if (selectedPosition == -1) {

                notes.add(note);

                Toast.makeText(this,
                        "Catatan berhasil disimpan",
                        Toast.LENGTH_SHORT).show();

            } else {

                notes.set(selectedPosition, note);

                Toast.makeText(this,
                        "Catatan berhasil diperbarui",
                        Toast.LENGTH_SHORT).show();
            }

            saveData();
            refreshList();
            clearForm();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Menyimpan data ke SharedPreferences
    private void saveData() {

        JSONArray array = new JSONArray();

        for (JSONObject note : notes) {
            array.put(note);
        }

        preferences.edit()
                .putString("notes", array.toString())
                .apply();
    }

    // Mengambil catatan yang tersimpan
    private void loadNotes() {

        String data = preferences.getString("notes", "[]");

        try {
            JSONArray array = new JSONArray(data);

            notes.clear();

            for (int i = 0; i < array.length(); i++) {
                notes.add(array.getJSONObject(i));
            }

            refreshList();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Memperbarui daftar catatan
    private void refreshList() {

        noteTitles.clear();

        for (JSONObject note : notes) {
            noteTitles.add(note.optString("title"));
        }

        adapter.notifyDataSetChanged();
    }

    // Mengosongkan form
    private void clearForm() {

        etTitle.setText("");
        etContent.setText("");

        selectedPosition = -1;
        btnSave.setText("Simpan Catatan");
    }
}
