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

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private List<OrderHistoryItem> orderList;
    private Context context;

    public OrderHistoryAdapter(List<OrderHistoryItem> orderList, Context context) {
        Collections.sort(orderList, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderHistoryItem order = orderList.get(position);
        holder.text1.setText("Order Date: " + new SimpleDateFormat("dd MMM yyyy HH:mm").format(order.getTimestamp()));

        double total = 0;
        for (Product p : order.getProducts()) {
            String unit = p.getUnit();

            switch (unit) {

                case "Pcs":
                    total = p.getPriceforPcs() * p.getQuantity();
                    break;
                case "Dz":
                    total = p.getPriceforDz() * p.getQuantity();
                    break;
                case "Bags":
                    total = p.getPriceforBags() * p.getQuantity();
                    break;
                case "Cr":
                    total = p.getPriceforCr() * p.getQuantity();
                    break;
            }
        }
        holder.text2.setText("Total: ₹" + total);

        holder.itemView.setOnClickListener(v -> showOrderDetails(order));
    }

    private void showOrderDetails(OrderHistoryItem order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Order Details");

        StringBuilder message = new StringBuilder();
        for (Product p : order.getProducts()) {

            int price = 0;
            String unit = p.getUnit();

            switch (unit) {

                case "Pcs":
                    price = p.getPriceforPcs();
                    break;
                case "Dz":
                    price = p.getPriceforDz();
                    break;
                case "Bags":
                    price = p.getPriceforBags();
                    break;
                case "Cr":
                    price = p.getPriceforCr();
                    break;
            }

            message.append(p.getName())
                    .append(" | Qty: ").append(p.getQuantity())
                    .append(" | Price: ").append(price)
                    .append("\n");
        }

        message.append("\nDate: ")
                .append(new SimpleDateFormat("dd MMM yyyy HH:mm").format(order.getTimestamp()));

        builder.setMessage(message.toString());
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}

