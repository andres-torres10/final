package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.models.Order;
import com.gamezone.store.utils.DateUtils;

import java.util.List;

/**
 * Adapter para mostrar pedidos en el historial.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onViewInvoice(Order order);
    }

    private final Context context;
    private List<Order> orders;
    private final OnOrderClickListener listener;

    public OrderAdapter(Context context, List<Order> orders, OnOrderClickListener listener) {
        this.context = context;
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvStatus, tvDate, tvProductsSummary, tvTotal;
        Button btnViewInvoice;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderNumber      = itemView.findViewById(R.id.tvOrderNumber);
            tvStatus           = itemView.findViewById(R.id.tvStatus);
            tvDate             = itemView.findViewById(R.id.tvDate);
            tvProductsSummary  = itemView.findViewById(R.id.tvProductsSummary);
            tvTotal            = itemView.findViewById(R.id.tvTotal);
            btnViewInvoice     = itemView.findViewById(R.id.btnViewInvoice);
        }

        void bind(Order order) {
            tvOrderNumber.setText(context.getString(R.string.order_number) + order.getId().substring(0, 8));
            tvDate.setText(DateUtils.formatDate(order.getCreatedAt()));
            tvProductsSummary.setText(order.getProductsSummary());
            tvTotal.setText(order.getFormattedTotal());

            // Estado con color
            tvStatus.setText(order.getStatus());
            int bgRes, colorRes;
            switch (order.getStatus()) {
                case Order.STATUS_PENDING:
                    bgRes = R.drawable.bg_status_pending;
                    colorRes = R.color.warning;
                    break;
                case Order.STATUS_PROCESSING:
                    bgRes = R.drawable.bg_status_processing;
                    colorRes = R.color.info;
                    break;
                case Order.STATUS_SHIPPED:
                    bgRes = R.drawable.bg_status_shipped;
                    colorRes = R.color.neon_blue;
                    break;
                case Order.STATUS_DELIVERED:
                    bgRes = R.drawable.bg_status_delivered;
                    colorRes = R.color.success;
                    break;
                default:
                    bgRes = R.drawable.bg_status_inactive;
                    colorRes = R.color.error;
            }
            tvStatus.setBackgroundResource(bgRes);
            tvStatus.setTextColor(context.getColor(colorRes));

            btnViewInvoice.setOnClickListener(v -> {
                if (listener != null) listener.onViewInvoice(order);
            });
        }
    }
}
