package com.example.tpinterface;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    EditText editNomForm;
    EditText editPrenomForm;
    EditText editDobForm;
    EditText editExperiencesForm;
    EditText editLanguesForm;
    EditText editFormationsForm;
    Button btnAjouterPortfolio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        editNomForm = findViewById(R.id.editNomForm);
        editPrenomForm = findViewById(R.id.editPrenomForm);
        editDobForm = findViewById(R.id.editDobForm);
        editExperiencesForm = findViewById(R.id.editExperiencesForm);
        editLanguesForm = findViewById(R.id.editLanguesForm);
        editFormationsForm = findViewById(R.id.editFormationsForm);
        btnAjouterPortfolio = findViewById(R.id.btnAjouterPortfolio);

        btnAjouterPortfolio.setOnClickListener(v -> {
            String nom = editNomForm.getText().toString().trim();
            String prenom = editPrenomForm.getText().toString().trim();
            String dob = editDobForm.getText().toString().trim();
            String experiences = editExperiencesForm.getText().toString().trim();
            String langues = editLanguesForm.getText().toString().trim();
            String formations = editFormationsForm.getText().toString().trim();

            if (nom.isEmpty() || prenom.isEmpty()) {
                Toast.makeText(SecondActivity.this,
                        "Veuillez renseigner le nom et le prénom",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(SecondActivity.this, PortfolioDisplayActivity.class);
            intent.putExtra("nom", nom);
            intent.putExtra("prenom", prenom);
            intent.putExtra("dob", dob);
            intent.putExtra("experiences", experiences);
            intent.putExtra("langues", langues);
            intent.putExtra("formations", formations);
            startActivity(intent);
        });
    }
}