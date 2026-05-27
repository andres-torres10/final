package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gamezone.store.R;
import com.gamezone.store.models.CartItem;

import java.util.List;

/**
 * Adapter para items del carrito de compras.
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartItemListener {
        void onQuantityChanged(CartItem item, int newQuantity);
        void onRemoveItem(CartItem item);
    }

    private final Context context;
    private List<CartItem> items;
    private final OnCartItemListener listener;

    public CartAdapter(Context context, List<CartItem> items, OnCartItemListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(List<CartItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName, tvCategory, tvPrice, tvQuantity;
        Button btnDecrease, btnIncrease;
        ImageButton btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct    = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvCategory    = itemView.findViewById(R.id.tvCategory);
            tvPrice       = itemView.findViewById(R.id.tvPrice);
            tvQuantity    = itemView.findViewById(R.id.tvQuantity);
            btnDecrease   = itemView.findViewById(R.id.btnDecrease);
            btnIncrease   = itemView.findViewById(R.id.btnIncrease);
            btnRemove     = itemView.findViewById(R.id.btnRemove);
        }

        void bind(CartItem item) {
            Glide.with(context)
                .load(item.getProductImage())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(imgProduct);

            tvProductName.setText(item.getProductName());
            tvCategory.setText(item.getCategory());
            tvPrice.setText(item.getFormattedSubtotal());
            tvQuantity.setText(String.valueOf(item.getQuantity()));

            btnDecrease.setOnClickListener(v -> {
                int newQty = item.getQuantity() - 1;
                if (newQty > 0 && listener != null) {
                    listener.onQuantityChanged(item, newQty);
                }
            });

            btnIncrease.setOnClickListener(v -> {
                int newQty = item.getQuantity() + 1;
                if (listener != null) {
                    listener.onQuantityChanged(item, newQty);
                }
            });

            btnRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveItem(item);
                }
            });
        }
    }
}
