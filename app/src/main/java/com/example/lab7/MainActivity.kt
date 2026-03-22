package com.example.lab7

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter
    private lateinit var rvStudents: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        rvStudents = findViewById(R.id.rvStudents)
        fabAdd = findViewById(R.id.fabAdd)

        setupRecyclerView()
        checkAndAddMockData()
        refreshData()

        fabAdd.setOnClickListener {
            showStudentDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = StudentAdapter(mutableListOf(), 
            onEditClick = { student -> showStudentDialog(student) },
            onDeleteClick = { student -> deleteStudent(student) }
        )
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = adapter
    }

    private fun checkAndAddMockData() {
        val existingStudents = dbHelper.getAllStudents()
        if (existingStudents.isEmpty()) {
            for (i in 1..10) {
                dbHelper.addStudent(Student(name = "Sinh viên $i", email = "sv$i@example.com"))
            }
        }
    }

    private fun refreshData() {
        val students = dbHelper.getAllStudents()
        adapter.updateData(students)
    }

    private fun showStudentDialog(student: Student?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_student, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEmail)

        student?.let {
            etName.setText(it.name)
            etEmail.setText(it.email)
        }

        AlertDialog.Builder(this)
            .setTitle(if (student == null) "Thêm Sinh viên" else "Cập nhật Sinh viên")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString()
                val email = etEmail.text.toString()
                if (name.isNotEmpty() && email.isNotEmpty()) {
                    if (student == null) {
                        dbHelper.addStudent(Student(name = name, email = email))
                    } else {
                        dbHelper.updateStudent(Student(id = student.id, name = name, email = email))
                    }
                    refreshData()
                } else {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteStudent(student: Student) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa ${student.name}?")
            .setPositiveButton("Xóa") { _, _ ->
                dbHelper.deleteStudent(student.id)
                refreshData()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
