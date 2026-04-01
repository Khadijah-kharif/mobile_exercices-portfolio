package com.example.tpinterface;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NoteActivity extends AppCompatActivity {

    EditText matiere,score;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        matiere=findViewById(R.id.editMatiere);
        score=findViewById(R.id.editScore);

        Button save=findViewById(R.id.btnSave);

        save.setOnClickListener(v -> {

            String mat = matiere.getText().toString().trim();
            String sc = score.getText().toString().trim();

            if(mat.isEmpty() || sc.isEmpty()){
                Toast.makeText(NoteActivity.this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            float scoreValue;

            try{
                scoreValue = Float.parseFloat(sc);
            }catch(Exception e){
                Toast.makeText(NoteActivity.this,
                        "Score invalide",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent result = new Intent();
            result.putExtra("matiere", mat);
            result.putExtra("score", scoreValue);

            setResult(RESULT_OK, result);
            finish();
        });

    }
}