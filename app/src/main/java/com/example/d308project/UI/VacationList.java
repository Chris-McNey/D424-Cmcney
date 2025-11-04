package com.example.d308project.UI;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.d308project.R;
import com.example.d308project.database.Repository;
import com.example.d308project.entities.Excursion;
import com.example.d308project.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

//Separate UI activities allow independent testing to facilitate scalability
public class VacationList extends AppCompatActivity {

    private Repository repository;
    private VacationAdapter vacationAdapter;
    private RecyclerView recyclerView;
    private SearchView searchView;
    private List<Vacation> allVacations = new ArrayList<>();
    private static final int CREATE_FILE_REQUEST_CODE = 100;
    private List<Vacation> reportVacations;
    private List<Excursion> reportExcursions;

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
        // FloatingActionButtons make adding vacations and excursions easy and intuitive for a user-friendly GUI
        FloatingActionButton fab = findViewById(R.id.floatingActionButton);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, VacationDetails.class);
            startActivity(intent);
        });

        loadVacations();

        //SearchView makes it easy to find the vacation or excursion users are looking for for a user-friendly GUI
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
        int id = item.getItemId();
        if (id == R.id.mysample) {
            insertSampleData();
            return true;
        } else if (id == R.id.generate_pdf) {
            generateVacationReport();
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

    private void generateVacationReport() {
        reportVacations = repository.getAllVacations();
        reportExcursions = repository.getAllExcursions();

        if (reportVacations.isEmpty()) {
            Toast.makeText(this, "No vacations to include in report.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_TITLE, "Vacation_Report.pdf");
        startActivityForResult(intent, CREATE_FILE_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CREATE_FILE_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri uri = data.getData();
                savePdfToUri(uri);
            }
        }
    }

    private void savePdfToUri(Uri uri) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint();
        titlePaint.setTextSize(18);
        titlePaint.setFakeBoldText(true);
        titlePaint.setColor(Color.BLACK);

        TextPaint textPaint = new TextPaint();
        textPaint.setTextSize(12);
        textPaint.setColor(Color.BLACK);

        int xMargin = 40;
        int y = 60;
        int pageHeight = pageInfo.getPageHeight();

        String timestamp = "Generated on: " + java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
        canvas.drawText(timestamp, xMargin, y, textPaint);
        y += 30;

        canvas.drawText("Vacation Report", xMargin, y, titlePaint);
        y += 30;

        for (Vacation v : reportVacations) {
            String vacationHeader = "Vacation: " + v.getVacationTitle() + " (" + v.getStartDate() + " - " + v.getEndDate() + ")";
            StaticLayout vacationLayout = new StaticLayout(
                    vacationHeader, textPaint, canvas.getWidth() - 2 * xMargin,
                    Layout.Alignment.ALIGN_NORMAL, 1.0f, 0, false);
            canvas.save();
            canvas.translate(xMargin, y);
            vacationLayout.draw(canvas);
            canvas.restore();
            y += vacationLayout.getHeight() + 10;

            String hotelLine = "Hotel: " + v.getVacationHotel();
            StaticLayout hotelLayout = new StaticLayout(
                    hotelLine, textPaint, canvas.getWidth() - 2 * xMargin,
                    Layout.Alignment.ALIGN_NORMAL, 1.0f, 0, false);
            canvas.save();
            canvas.translate(xMargin, y);
            hotelLayout.draw(canvas);
            canvas.restore();
            y += hotelLayout.getHeight() + 10;

            for (Excursion e : reportExcursions) {
                if (e.getVacationID() == v.getVacationId()) {
                    String excursionText = "- Excursion: " + e.getExcursionTitle() + " (" + e.getExcursionDate() + ")";
                    StaticLayout excursionLayout = new StaticLayout(
                            excursionText, textPaint, canvas.getWidth() - 2 * xMargin,
                            Layout.Alignment.ALIGN_NORMAL, 1.0f, 0, false);

                    if (y + excursionLayout.getHeight() > pageHeight - 60) {
                        pdfDocument.finishPage(page);
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 60;
                    }

                    canvas.save();
                    canvas.translate(xMargin, y);
                    excursionLayout.draw(canvas);
                    canvas.restore();
                    y += excursionLayout.getHeight() + 10;
                }
            }

            y += 20;
            if (y > pageHeight - 60) {
                pdfDocument.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 60;
            }
        }

        pdfDocument.finishPage(page);

        try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
            pdfDocument.writeTo(outputStream);
            Toast.makeText(this, "PDF saved successfully!", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            pdfDocument.close();

        }
    }
}