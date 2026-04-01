package com.example.tpinterface;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PortfolioDisplayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_portfolio_display);

        TextView tvDisplayNom = findViewById(R.id.tvDisplayNom);
        TextView tvDisplayPrenom = findViewById(R.id.tvDisplayPrenom);
        TextView tvDisplayDob = findViewById(R.id.tvDisplayDob);
        TextView tvDisplayExperiences = findViewById(R.id.tvDisplayExperiences);
        TextView tvDisplayLangues = findViewById(R.id.tvDisplayLangues);
        TextView tvDisplayFormations = findViewById(R.id.tvDisplayFormations);

        String nom = getIntent().getStringExtra("nom");
        String prenom = getIntent().getStringExtra("prenom");
        String dob = getIntent().getStringExtra("dob");
        String experiences = getIntent().getStringExtra("experiences");
        String langues = getIntent().getStringExtra("langues");
        String formations = getIntent().getStringExtra("formations");

        if (nom == null) nom = "N/A";
        if (prenom == null) prenom = "N/A";
        if (dob == null) dob = "N/A";
        if (experiences == null || experiences.isEmpty()) experiences = "Aucune expérience renseignée";
        if (langues == null || langues.isEmpty()) langues = "Aucune langue renseignée";
        if (formations == null || formations.isEmpty()) formations = "Aucune formation renseignée";

        tvDisplayNom.setText(getString(R.string.display_nom) + " " + nom);
        tvDisplayPrenom.setText(getString(R.string.display_prenom) + " " + prenom);
        tvDisplayDob.setText(getString(R.string.display_dob) + " " + dob);
        tvDisplayExperiences.setText(getString(R.string.display_experiences) + "\n" + experiences);
        tvDisplayLangues.setText(getString(R.string.display_langues) + "\n" + langues);
        tvDisplayFormations.setText(getString(R.string.display_formations) + "\n" + formations);

        Button btnRetour = findViewById(R.id.btnRetourPortfolio);
        btnRetour.setOnClickListener(v -> finish());
    }
}
