package com.gamezone.store.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.models.User;

import java.util.List;

/**
 * Adapter para mostrar usuarios en el panel admin.
 */
public class UserAdminAdapter extends RecyclerView.Adapter<UserAdminAdapter.ViewHolder> {

    private final Context context;
    private List<User> users;

    public UserAdminAdapter(Context context, List<User> users) {
        this.context = context;
        this.users = users;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void updateUsers(List<User> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvUserPhone, tvRole;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName  = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvRole      = itemView.findViewById(R.id.tvRole);
        }

        void bind(User user) {
            tvUserName.setText(user.getFullName());
            tvUserEmail.setText(user.getEmail());
            tvUserPhone.setText(user.getPhone() != null ? user.getPhone() : "Sin teléfono");

            if (user.isAdmin()) {
                tvRole.setText("Admin");
                tvRole.setBackgroundResource(R.drawable.bg_status_processing);
                tvRole.setTextColor(context.getColor(R.color.info));
            } else {
                tvRole.setText("Usuario");
                tvRole.setBackgroundResource(R.drawable.bg_status_active);
                tvRole.setTextColor(context.getColor(R.color.success));
            }
        }
    }
}
