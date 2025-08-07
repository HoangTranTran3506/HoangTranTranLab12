// Hoang Tran Tran - N01613506
package hoangtran.tran.n01613506.lab12;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class Ho11angFragment extends Fragment {
    private EditText courseNameEdt, courseDescEdt;
    private CourseAdapter adapter;
    private ArrayList<CourseModal> courseModalArrayList;
    private DatabaseReference databaseReference;
    private boolean isUpdatingCourseName = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.ho11ang_fragment, container, false);

        courseNameEdt = view.findViewById(R.id.hoa_idEdtCourseName);
        courseDescEdt = view.findViewById(R.id.hoa_idEdtCourseDescription);
        Button addBtn = view.findViewById(R.id.hoa_idBtnAdd);
        Button deleteBtn = view.findViewById(R.id.hoa_idBtnDelete);
        RecyclerView courseRV = view.findViewById(R.id.hoa_idRVCourses);

        courseModalArrayList = new ArrayList<>();
        adapter = new CourseAdapter(courseModalArrayList, getActivity());
        courseRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        courseRV.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference(getString(R.string.courses));

        loadDataFromFirebase();

        courseNameEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdatingCourseName) {
                    return;
                }
                isUpdatingCourseName = true;
                String upperCaseText = s.toString().toUpperCase();
                courseNameEdt.setText(upperCaseText);
                courseNameEdt.setSelection(upperCaseText.length());
                isUpdatingCourseName = false;
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        addBtn.setOnClickListener(v -> {
            String courseName = courseNameEdt.getText().toString();
            String courseDesc = courseDescEdt.getText().toString();

            if (courseName.isEmpty()) {
                courseNameEdt.setError(getString(R.string.field_cannot_be_empty));
                return;
            }

            if (courseDesc.isEmpty()) {
                courseDescEdt.setError(getString(R.string.field_cannot_be_empty));
                return;
            }

            if (!Pattern.matches("[A-Z]{4}-\\d{3,4}", courseName)) {
                courseNameEdt.setError(getString(R.string.invalid_course_name_format));
                return;
            }

            String courseId = databaseReference.push().getKey();
            CourseModal course = new CourseModal(courseId, courseName, courseDesc);

            if (courseId != null) {
                databaseReference.child(courseId).setValue(course).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        courseNameEdt.getText().clear();
                        courseDescEdt.getText().clear();
                        Toast.makeText(getActivity(), R.string.course_added_successfully, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), R.string.failed_to_add_course, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(getActivity(), R.string.failed_to_generate_id, Toast.LENGTH_SHORT).show();
            }
        });

        deleteBtn.setOnClickListener(v -> {
            if (courseModalArrayList.isEmpty()) {
                Toast.makeText(getActivity(), R.string.no_data_to_delete, Toast.LENGTH_SHORT).show();
                return;
            }

            databaseReference.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    courseModalArrayList.clear();
                    Toast.makeText(getActivity(), R.string.data_deleted, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), R.string.failed_to_delete_data, Toast.LENGTH_SHORT).show();
                }
            });
        });

        adapter.setOnItemLongClickListener(position -> {
            CourseModal selectedCourse = courseModalArrayList.get(position);
            String courseId = selectedCourse.getId();

            if (courseId != null) {
                databaseReference.child(courseId).removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getActivity(), R.string.record_deleted_successfully, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), R.string.failed_to_delete_record, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(getActivity(), R.string.course_id_is_null, Toast.LENGTH_SHORT).show();
            }
        });


        return view;
    }

    private void loadDataFromFirebase() {
        databaseReference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                CourseModal course = snapshot.getValue(CourseModal.class);
                if (course != null) {
                    courseModalArrayList.add(course);
                    adapter.notifyItemInserted(courseModalArrayList.size() - 1);
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                CourseModal updatedCourse = snapshot.getValue(CourseModal.class);
                if (updatedCourse != null) {
                    for (int i = 0; i < courseModalArrayList.size(); i++) {
                        if (courseModalArrayList.get(i).getId().equals(updatedCourse.getId())) {
                            courseModalArrayList.set(i, updatedCourse);
                            adapter.notifyItemChanged(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                String courseId = snapshot.getKey();
                for (int i = 0; i < courseModalArrayList.size(); i++) {
                    if (courseModalArrayList.get(i).getId().equals(courseId)) {
                        courseModalArrayList.remove(i);
                        adapter.notifyItemRemoved(i);
                        break;
                    }
                }
            }
            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), getString(R.string.failed_to_load_data) + " " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
