package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gamezone.store.R;
import com.gamezone.store.models.Product;

import java.util.List;

/**
 * Adapter para productos en el panel admin.
 */
public class ProductAdminAdapter extends RecyclerView.Adapter<ProductAdminAdapter.ViewHolder> {

    public interface OnProductAdminListener {
        void onEdit(Product product);
        void onDelete(Product product);
    }

    private final Context context;
    private List<Product> products;
    private final OnProductAdminListener listener;

    public ProductAdminAdapter(Context context, List<Product> products, OnProductAdminListener listener) {
        this.context = context;
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(products.get(position));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateProducts(List<Product> newProducts) {
        this.products = newProducts;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName, tvCategory, tvPrice, tvStock, tvStatus;
        ImageButton btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct    = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvCategory    = itemView.findViewById(R.id.tvCategory);
            tvPrice       = itemView.findViewById(R.id.tvPrice);
            tvStock       = itemView.findViewById(R.id.tvStock);
            tvStatus      = itemView.findViewById(R.id.tvStatus);
            btnEdit       = itemView.findViewById(R.id.btnEdit);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
        }

        void bind(Product product) {
            Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(imgProduct);

            tvProductName.setText(product.getName());
            tvCategory.setText(product.getCategory());
            tvPrice.setText(product.getFormattedPrice());
            tvStock.setText("Stock: " + product.getStock());

            // Estado
            if (product.isAvailable() && product.getStock() > 0) {
                tvStatus.setText("Disponible");
                tvStatus.setBackgroundResource(R.drawable.bg_status_active);
                tvStatus.setTextColor(context.getColor(R.color.success));
            } else {
                tvStatus.setText("No disponible");
                tvStatus.setBackgroundResource(R.drawable.bg_status_inactive);
                tvStatus.setTextColor(context.getColor(R.color.error));
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(product);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(product);
            });
        }
    }
}
