package com.rafid.posttest8

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rafid.posttest8.databinding.ItemBookBinding

class BookAdapter(
    private val books: List<Book>,
    private val onItemClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit
) :
    RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(book: Book){
            binding.tvTitle.text = book.judulTugas
            binding.tvDeskripsi.text = book.deskripsi
            binding.tvDeadline.text = book.deadline

            binding.root.setOnClickListener {
                onItemClick(book)
            }

            binding.ivDelete.setOnClickListener {
                onDeleteClick(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)
    }

    override fun getItemCount() = books.size
}