package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gamezone.store.GameZoneApp;
import com.gamezone.store.R;
import com.gamezone.store.models.CartItem;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.FirebaseService;

import java.util.List;

/**
 * Adapter para mostrar productos en RecyclerView.
 * Soporta vista de card horizontal y grid.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final Context context;
    private List<Product> products;
    private double exchangeRate;
    private final OnProductClickListener listener;

    public ProductAdapter(Context context, List<Product> products,
                          double exchangeRate, OnProductClickListener listener) {
        this.context = context;
        this.products = products;
        this.exchangeRate = exchangeRate;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
            .inflate(R.layout.item_product_card, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    public void updateExchangeRate(double rate) {
        this.exchangeRate = rate;
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        ImageButton btnFavorite;
        TextView tvCategory, tvProductName, tvPrice, tvPriceCOP, tvOutOfStock;
        Button btnAddToCart;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct    = itemView.findViewById(R.id.imgProduct);
            btnFavorite   = itemView.findViewById(R.id.btnFavorite);
            tvCategory    = itemView.findViewById(R.id.tvCategory);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice       = itemView.findViewById(R.id.tvPrice);
            tvPriceCOP    = itemView.findViewById(R.id.tvPriceCOP);
            tvOutOfStock  = itemView.findViewById(R.id.tvOutOfStock);
            btnAddToCart  = itemView.findViewById(R.id.btnAddToCart);
        }

        void bind(Product product) {
            // Imagen
            Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(imgProduct);

            // Datos
            tvCategory.setText(product.getCategory());
            tvProductName.setText(product.getName());
            tvPrice.setText(product.getFormattedPrice());
            tvPriceCOP.setText(product.getFormattedPriceCOP(exchangeRate));

            // Stock
            if (product.getStock() <= 0 || !product.isAvailable()) {
                tvOutOfStock.setVisibility(View.VISIBLE);
                btnAddToCart.setEnabled(false);
                btnAddToCart.setAlpha(0.5f);
            } else {
                tvOutOfStock.setVisibility(View.GONE);
                btnAddToCart.setEnabled(true);
                btnAddToCart.setAlpha(1f);
            }

            // Favorito
            boolean isFav = GameZoneApp.getInstance().isFavorite(product.getId());
            btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite);
            btnFavorite.setColorFilter(context.getColor(isFav ? R.color.error : R.color.text_muted));

            // Click en favorito
            btnFavorite.setOnClickListener(v -> {
                boolean nowFav = GameZoneApp.getInstance().toggleFavorite(product.getId());
                btnFavorite.setImageResource(nowFav ? R.drawable.ic_favorite : R.drawable.ic_favorite);
                btnFavorite.setColorFilter(context.getColor(nowFav ? R.color.error : R.color.text_muted));
                Toast.makeText(context,
                    nowFav ? context.getString(R.string.added_to_favorites)
                           : context.getString(R.string.removed_from_favorites),
                    Toast.LENGTH_SHORT).show();
            });

            // Click en agregar al carrito
            btnAddToCart.setOnClickListener(v -> {
                CartItem item = new CartItem(
                    FirebaseService.getInstance().getCurrentUser().getUid(),
                    product, 1);

                FirebaseService.getInstance().addToCart(item, new FirebaseService.VoidCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(context, R.string.product_added_cart, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                    }
                });
            });

            // Click en el card completo
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onProductClick(product);
            });
        }
    }
}
