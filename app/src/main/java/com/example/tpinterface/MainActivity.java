package com.example.tpinterface;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.*;

import android.content.Intent;
import android.net.Uri;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.content.Context;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.example.tpinterface.adapter.NoteAdapter;
import com.example.tpinterface.model.Note;

// 🔥 VOLLEY IMPORTS
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.OutputStream;

import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    EditText editNom, editPrenom, editClasse, editRemarque;
    ImageView imageUser;
    Button btnSave, btnCall, btnPortfolio;

    ListView listNotes;
    NoteAdapter adapter;

    boolean changed = false;

    String phone = "";
    String sessionToken = "";
    String userId = "";

    private static final boolean PROFILE_USE_VOLLEY = false;
    private static final String PROFILE_URL = "https://belatar.name/rest/profile.php";
    private static final String LOGIN = "test";
    private static final String PASSWORD = "test";

    private static final int LOCATION_PERMISSION_CODE = 100;

    ArrayList<Note> notes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editNom = findViewById(R.id.edtNom);
        editPrenom = findViewById(R.id.edtPrenom);
        editClasse = findViewById(R.id.edtClasse);
        editRemarque = findViewById(R.id.edtRemarques);

        imageUser = findViewById(R.id.profileImage);

        btnSave = findViewById(R.id.btnSave);
        btnCall = findViewById(R.id.btnCall);
        btnPortfolio = findViewById(R.id.btnPortfolio);
        btnCall.setEnabled(false);

        listNotes = findViewById(R.id.listNotes);

        if(listNotes != null){
            adapter = new NoteAdapter(this, notes);
            listNotes.setAdapter(adapter);
        }

        loadSamplePortfolio();
        checkLocationPermission();

        // 🔁 changer image
        imageUser.setOnClickListener(v -> {

            if (!changed) {
                imageUser.setImageResource(R.drawable.user2);
                changed = true;
            } else {
                imageUser.setImageResource(R.drawable.user1);
                changed = false;
            }

        });

        // 📞 appel
        btnCall.setOnClickListener(v -> {

            if (!phone.isEmpty()) {

                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);

            } else {

                Toast.makeText(this,
                        "Numéro non disponible",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // 💾 enregistrer + passer nom
        btnSave.setOnClickListener(v -> {

            if(!sessionToken.isEmpty()){
                new UpdateProfileTask().execute();
                Toast.makeText(this, "Profil mis à jour et projet ajouté", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Mode hors ligne : projet ajouté localement", Toast.LENGTH_SHORT).show();
            }

            Intent intent = new Intent(MainActivity.this, NoteActivity.class);
            intent.putExtra("nom", editNom.getText().toString());
            startActivityForResult(intent,1);
        });

        btnPortfolio.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            intent.putExtra("nom", editNom.getText().toString());
            intent.putExtra("prenom", editPrenom.getText().toString());
            intent.putExtra("classe", editClasse.getText().toString());
            intent.putExtra("bio", editRemarque.getText().toString());
            startActivity(intent);
        });

        if (isConnected()) {
            new LoginTask().execute();
        } else {
            Toast.makeText(this,
                    "Pas de connexion internet",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSamplePortfolio() {

        if (!notes.isEmpty())
            return;

        notes.add(new Note("Application portfolio", 16));
        notes.add(new Note("Commerce mobile", 14));
        notes.add(new Note("Interface utilisateur", 15));
        notes.add(new Note("Projet final mobile", 17));

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    // 🔐 permission GPS
    private void checkLocationPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)

                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "Permission GPS accordée",
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(this,
                        "Permission GPS refusée",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 🌐 connexion
    public boolean isConnected() {

        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo net = cm.getActiveNetworkInfo();

        return net != null && net.isConnected();
    }

    // 🔐 LOGIN
    private class LoginTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {

            String result = "";

            try {

                URL url = new URL("https://belatar.name/rest/login.php");

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "login=test&passwd=test";

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.flush();
                os.close();

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(conn.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null)
                    result += line;

            } catch (Exception e) {
                e.printStackTrace();
            }

            return result;
        }

        @Override
        protected void onPostExecute(String result) {

            try {

                JSONObject json = new JSONObject(result);

                if (json.has("error")) {

                    Toast.makeText(MainActivity.this,
                            json.getString("error"),
                            Toast.LENGTH_LONG).show();
                    return;
                }

                sessionToken = json.getString("sessionToken");
                userId = json.optString("id", userId);

                if (PROFILE_USE_VOLLEY) {
                    getProfileWithVolley();
                } else if (!userId.isEmpty()) {
                    new ProfileHttpTask().execute(userId);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // � HttpURLConnection + AsyncTask
    private class ProfileHttpTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {

            String result = "";
            String profileId = params.length > 0 ? params[0] : userId;

            try {
                URL url = new URL(PROFILE_URL);

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                String postData = "login=" + LOGIN + "&passwd=" + PASSWORD + "&id=" + profileId + "&notes=1";
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    result += line;
                }
                reader.close();
                conn.disconnect();

            } catch (Exception e) {
                e.printStackTrace();
            }

            return result;
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null || result.isEmpty()) {
                Toast.makeText(MainActivity.this,
                        "Erreur de lecture du profil",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            parseJSON(result);
        }
    }

    // 🔥 VOLLEY
    private void getProfileWithVolley() {

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                PROFILE_URL,
                response -> {

                    Log.d("VOLLEY", response);
                    parseJSON(response);

                },
                error -> {

                    Log.e("VOLLEY", error.toString());

                    Toast.makeText(this,
                            "Erreur Volley",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("login", LOGIN);
                params.put("passwd", PASSWORD);
                params.put("id", userId);
                params.put("notes", "1");
                return params;
            }
        };

        queue.add(request);
    }

    // 📦 JSON
    public void parseJSON(String data) {

        try {

            JSONObject json = new JSONObject(data);

            editNom.setText(json.optString("nom", ""));
            editPrenom.setText(json.optString("prenom", ""));
            editClasse.setText(json.optString("classe", ""));
            editRemarque.setText(json.optString("remarque", ""));

            phone = json.optString("phone", "");
            btnCall.setEnabled(!phone.isEmpty());

            String image = json.optString("photo", "");
            if (!image.isEmpty()) {
                if (!image.startsWith("http")) {
                    image = "https://belatar.name/images/" + image;
                }
                new ImageTask().execute(image);
            }

            JSONArray notesArray = json.optJSONArray("notes");

            if(notesArray != null){

                notes.clear();

                for(int i=0; i<notesArray.length(); i++){

                    JSONObject obj = notesArray.getJSONObject(i);

                    String mat = obj.optString("label");
                    float sc = (float) obj.optDouble("score");

                    notes.add(new Note(mat, sc));
                }

                if(adapter != null){
                    adapter.notifyDataSetChanged();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🖼️ IMAGE
    private class ImageTask extends AsyncTask<String, Void, Bitmap> {

        @Override
        protected Bitmap doInBackground(String... strings) {

            try {
                InputStream input = new URL(strings[0]).openStream();
                return BitmapFactory.decodeStream(input);
            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {

            if (bitmap != null)
                imageUser.setImageBitmap(bitmap);
        }
    }

    // 🔄 RESULTAT NOTE
    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == 1 && resultCode == RESULT_OK){

            if(data != null){

                String mat = data.getStringExtra("matiere");
                float score = data.getFloatExtra("score",0);

                notes.add(new Note(mat,score));

                Toast.makeText(this,
                        "Note ajoutée",
                        Toast.LENGTH_SHORT).show();

                if(adapter != null){
                    adapter.notifyDataSetChanged();
                }
            }
        }
    }

    // 🔁 LIFECYCLE
    @Override protected void onStart(){ super.onStart(); Log.d("LIFECYCLE","onStart"); }
    @Override protected void onResume(){ super.onResume(); Log.d("LIFECYCLE","onResume"); }
    @Override protected void onPause(){ super.onPause(); Log.d("LIFECYCLE","onPause"); }
    @Override protected void onStop(){ super.onStop(); Log.d("LIFECYCLE","onStop"); }
    @Override protected void onDestroy(){ super.onDestroy(); Log.d("LIFECYCLE","onDestroy"); }

    // 🔄 UPDATE PROFILE
    private class UpdateProfileTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {

            String result = "";

            try {

                URL url = new URL("https://belatar.name/rest/updateProfile.php");

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData =
                        "sessionToken=" + sessionToken +
                                "&nom=" + editNom.getText().toString().trim() +
                                "&prenom=" + editPrenom.getText().toString().trim() +
                                "&classe=" + editClasse.getText().toString().trim() +
                                "&remarque=" + editRemarque.getText().toString().trim();

                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.flush();
                os.close();

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(conn.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null)
                    result += line;

            } catch (Exception e) {
                e.printStackTrace();
            }

            return result;
        }

        @Override
        protected void onPostExecute(String result) {

            Toast.makeText(MainActivity.this,
                    "Profil mis à jour",
                    Toast.LENGTH_SHORT).show();
        }
    }
}