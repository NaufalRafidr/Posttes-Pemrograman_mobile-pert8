package com.rafid.posttest8

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.firebase.database.DatabaseReference
import com.rafid.posttest8.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {

    fun show(book: Book? = null) {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(context)
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        if (book != null) {
            dialogBinding.tvDialogTitle.text = "Edit Tugas"
            dialogBinding.editTextTitleBook.setText(book.judulTugas)
            dialogBinding.editTextRelease.setText(book.deskripsi)
            dialogBinding.editTextDeadline.setText(book.deadline)
        }

        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

                    dialogBinding.editTextDeadline.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }

        dialogBinding.btnSimpan.setOnClickListener {
            val title = dialogBinding.editTextTitleBook.text.toString()
            val release = dialogBinding.editTextRelease.text.toString()
            val deadline = dialogBinding.editTextDeadline.text.toString()

            if (title.isEmpty() || deadline.isEmpty()) {
                Toast.makeText(context, "Judul dan Deadline harus diisi!", Toast.LENGTH_SHORT).show()
            } else {
                if (book != null) {
                    updateDataInFirebase(book.id!!, title, release, deadline)
                } else {
                    saveDataToFirebase(title, release, deadline)
                }
                dialog.dismiss()
            }
        }

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveDataToFirebase(title: String, release: String, deadline: String) {
        val id = booksRef.push().key
        val newBook = Book(id, title, release, deadline)

        id?.let {
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Data berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateDataInFirebase(id: String, title: String, release: String, deadline: String) {
        val updatedBook = Book(id, title, release, deadline)
        booksRef.child(id).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Data berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
    }
}