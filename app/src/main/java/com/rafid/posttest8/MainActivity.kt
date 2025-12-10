package com.rafid.posttest8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rafid.posttest8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var rvBooks: RecyclerView
    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvBooks = binding.rvBooks
        rvBooks.layoutManager = LinearLayoutManager(this)

        booksRef = FirebaseDatabase.getInstance().getReference("tugas")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {

        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val books = mutableListOf<Book>()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.id = data.key
                    book?.let { books.add(it) }
                }

                if (books.isEmpty()) {
                    binding.layoutNoTasks.visibility = View.VISIBLE
                    binding.rvBooks.visibility = View.GONE
                } else {
                    binding.layoutNoTasks.visibility = View.GONE
                    binding.rvBooks.visibility = View.VISIBLE
                }

                rvBooks.adapter = BookAdapter(books, {
                    val dialog = AddBookDialog(this@MainActivity, booksRef)
                    dialog.show(it)
                }, {
                    deleteTask(it)
                })
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            val dialog = AddBookDialog(this, booksRef)
            dialog.show()
        }
    }

    private fun deleteTask(book: Book) {
        book.id?.let {
            booksRef.child(it).removeValue()
                .addOnSuccessListener {
                    Snackbar.make(binding.root, "Tugas diperbarui", Snackbar.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}