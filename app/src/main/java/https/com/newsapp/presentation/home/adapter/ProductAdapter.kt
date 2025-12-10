package https.com.newsapp.presentation.home.adapter

import https.com.newsapp.data.model.Product
import https.com.newsapp.databinding.ItemProductBinding
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/**
 * Адаптер для отображения списка продуктов в RecyclerView.
 * Использует DiffUtil для эффективного обновления списка.
 */
class ProductAdapter(
    private val onProductClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding, onProductClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder для отображения одного продукта.
     */
    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onProductClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        /**
         * Привязывает данные продукта к UI элементам.
         */
        fun bind(product: Product) {
            binding.tvProductTitle.text = product.title
            binding.tvProductPrice.text = "$${product.price}"

            product.brand?.let {
                binding.tvProductBrand.text = "Brand: $it"
            }

            product.category?.let {
                binding.tvProductCategory.text = "Category: $it"
            }

            product.rating?.let {
                binding.tvProductRating.text = "Rating: ⭐ $it"
            }

            product.stock?.let {
                binding.tvProductStock.text = "Stock: $it units"
            }

            // Обработка клика на элемент
            binding.root.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    /**
     * DiffUtil Callback для эффективного сравнения продуктов.
     */
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}