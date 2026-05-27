package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.models.Payment;
import com.gamezone.store.utils.DateUtils;

import java.util.List;

/**
 * Adapter para mostrar pagos en el historial (admin).
 */
public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private final Context context;
    private List<Payment> payments;

    public PaymentAdapter(Context context, List<Payment> payments) {
        this.context = context;
        this.payments = payments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(payments.get(position));
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    public void updatePayments(List<Payment> newPayments) {
        this.payments = newPayments;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPaymentId, tvAmount, tvUserEmail, tvDate, tvMethod, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPaymentId = itemView.findViewById(R.id.tvPaymentId);
            tvAmount    = itemView.findViewById(R.id.tvAmount);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvDate      = itemView.findViewById(R.id.tvDate);
            tvMethod    = itemView.findViewById(R.id.tvMethod);
            tvStatus    = itemView.findViewById(R.id.tvStatus);
        }

        void bind(Payment payment) {
            tvPaymentId.setText("Pago #" + payment.getId().substring(0, 8));
            tvAmount.setText(payment.getFormattedAmount());
            tvUserEmail.setText(payment.getUserEmail());
            tvDate.setText(DateUtils.formatDateTime(payment.getCreatedAt()));
            tvMethod.setText(payment.getMethod());
            tvStatus.setText("Completado");
        }
    }
}
