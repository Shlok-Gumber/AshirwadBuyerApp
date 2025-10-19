package com.shlok.ashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private final List<OrderHistoryItem> orderList;
    private final Context context;

    public OrderHistoryAdapter(List<OrderHistoryItem> orderList, Context context) {

        Collections.sort(orderList, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderHistoryItem order = orderList.get(position);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy | HH:mm", Locale.getDefault());
        holder.orderDate.setText(dateFormat.format(order.getTimestamp()));

        double total = 0;
        for (Product p : order.getProducts()) {
            switch (p.getUnit()) {
                case "Pcs":
                    total += p.getPriceforPcs() * p.getQuantity();
                    break;
                case "Dz":
                    total += p.getPriceforDz() * p.getQuantity();
                    break;
                case "Bags":
                    total += p.getPriceforBags() * p.getQuantity();
                    break;
                case "Cr":
                    total += p.getPriceforCr() * p.getQuantity();
                    break;
            }
        }

        holder.orderTotal.setText("Total: ₹" + total);

        holder.itemView.setOnClickListener(v -> showOrderDetails(order));
    }

    private void showOrderDetails(OrderHistoryItem order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Order Details");

        StringBuilder message = new StringBuilder();
        for (Product p : order.getProducts()) {
            int price = 0;
            switch (p.getUnit()) {
                case "Pcs": price = p.getPriceforPcs(); break;
                case "Dz": price = p.getPriceforDz(); break;
                case "Bags": price = p.getPriceforBags(); break;
                case "Cr": price = p.getPriceforCr(); break;
            }

            message.append("• ").append(p.getName())
                    .append("\n\tQty: ").append(p.getQuantity()).append(" ").append(p.getUnit())
                    .append("\n\tPrice: ₹").append(price)
                    .append("\n\n");
        }

        message.append("Date: ")
                .append(new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(order.getTimestamp()));

        builder.setMessage(message.toString());
        builder.setPositiveButton("OK", null);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_translucent_bg);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();

        TextView titleView = dialog.findViewById(context.getResources().getIdentifier("alertTitle", "id", "android"));
        if (titleView != null) {
            titleView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        }
    }


    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderDate, orderTotal;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderDate = itemView.findViewById(R.id.orderDate);
            orderTotal = itemView.findViewById(R.id.orderTotal);
        }
    }
}
