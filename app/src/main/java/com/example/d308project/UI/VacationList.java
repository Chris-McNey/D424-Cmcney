package com.example.d308project.UI;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.d308project.R;
import com.example.d308project.database.Repository;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class VacationList extends AppCompatActivity {

    private Repository repository;
    private VacationAdapter vacationAdapter;
    private RecyclerView recyclerView;
    private SearchView searchView;
    private List<Vacation> allVacations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        repository = new Repository(getApplication());

        searchView = findViewById(R.id.searchView);
        searchView.setIconifiedByDefault(false);
        searchView.setFocusable(false);
        searchView.clearFocus();
        recyclerView = findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);

        FloatingActionButton fab = findViewById(R.id.floatingActionButton);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, VacationDetails.class);
            startActivity(intent);
        });

        loadVacations();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterVacations(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterVacations(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVacations();
    }

    private void loadVacations() {
        allVacations = repository.getAllVacations();
        vacationAdapter.setVacations(allVacations);
    }

    private void filterVacations(String query) {
        List<Vacation> filtered = new ArrayList<>();
        for (Vacation v : allVacations) {
            if (v.getVacationTitle().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(v);
            }
        }
        vacationAdapter.setVacations(filtered);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.mysample) {
            insertSampleData();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void insertSampleData() {
        Vacation osaka = new Vacation(0, "Osaka", "Imperial Hotel", "03/01/25", "03/06/25");
        Vacation sriLanka = new Vacation(0, "Sri Lanka", "Ceylon Resort", "06/15/25", "06/22/25");
        Vacation curitiba = new Vacation(0, "Curitiba", "Botanical Inn", "09/10/25", "09/15/25");

        repository.insert(osaka);
        repository.insert(sriLanka);
        repository.insert(curitiba);

        Excursion osakaFoodTour = new Excursion(0, "Osaka Food Tour", 1, "03/02/25");
        Excursion osakaCastleVisit = new Excursion(0, "Osaka Castle Visit", 1, "03/04/25");
        Excursion sriLankaSafari = new Excursion(0, "Safari Adventure", 2, "06/16/25");
        Excursion sriLankaBeach = new Excursion(0, "Tropical Beach Day", 2, "06/18/25");
        Excursion curitibaMuseum = new Excursion(0, "Oscar Niemeyer Museum Visit", 3, "09/11/25");
        Excursion curitibaBotanical = new Excursion(0, "Botanical Garden Walk", 3, "09/13/25");

        repository.insert(osakaFoodTour);
        repository.insert(osakaCastleVisit);
        repository.insert(sriLankaSafari);
        repository.insert(sriLankaBeach);
        repository.insert(curitibaMuseum);
        repository.insert(curitibaBotanical);

        loadVacations();
    }
}
