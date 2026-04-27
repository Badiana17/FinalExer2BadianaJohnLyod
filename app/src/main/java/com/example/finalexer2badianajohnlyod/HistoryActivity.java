package com.example.finalexer2badianajohnlyod;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvOverallGpa, tvTotalRecords;
    private GradeAdapter adapter;
    private List<GradeRecord> gradeList;
    private DatabaseReference mGradesDb;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar_history);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvHistory = findViewById(R.id.rv_history);
        tvOverallGpa = findViewById(R.id.tv_overall_gpa);
        tvTotalRecords = findViewById(R.id.tv_total_records);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        gradeList = new ArrayList<>();
        adapter = new GradeAdapter(gradeList);
        rvHistory.setAdapter(adapter);

        uid = FirebaseAuth.getInstance().getUid();
        mGradesDb = FirebaseDatabase.getInstance().getReference("grades").child(uid);

        loadHistory();
    }

    private void loadHistory() {
        mGradesDb.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                gradeList.clear();
                double totalPointEquiv = 0;
                int count = 0;

                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    GradeRecord record = postSnapshot.getValue(GradeRecord.class);
                    if (record != null) {
                        gradeList.add(0, record); // Newest first
                        totalPointEquiv += record.getPointEquivalent();
                        count++;
                    }
                }
                adapter.notifyDataSetChanged();

                if (count > 0) {
                    double gwa = totalPointEquiv / count;
                    tvOverallGpa.setText(String.format(Locale.US, "%.2f", gwa));
                    tvTotalRecords.setText("Based on " + count + " records");
                } else {
                    tvOverallGpa.setText("0.00");
                    tvTotalRecords.setText("No records found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private static class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.ViewHolder> {
        private final List<GradeRecord> list;

        GradeAdapter(List<GradeRecord> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade_record, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GradeRecord record = list.get(position);
            holder.tvSemester.setText(record.getSemester());
            holder.tvFinalGrade.setText(String.format(Locale.US, "%.2f", record.getPointEquivalent()));
            holder.tvGrades.setText("Midterm: " + record.getMidtermGrade() + " | Finals: " + record.getFinalsGrade());
            holder.tvDescriptive.setText(record.getDescriptiveGrade());
            holder.tvTimestamp.setText(record.getTimestamp());
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvSemester, tvFinalGrade, tvGrades, tvDescriptive, tvTimestamp;
            ViewHolder(View itemView) {
                super(itemView);
                tvSemester = itemView.findViewById(R.id.tv_item_semester);
                tvFinalGrade = itemView.findViewById(R.id.tv_item_final_grade);
                tvGrades = itemView.findViewById(R.id.tv_item_grades);
                tvDescriptive = itemView.findViewById(R.id.tv_item_descriptive);
                tvTimestamp = itemView.findViewById(R.id.tv_item_timestamp);
            }
        }
    }
}