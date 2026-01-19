package com.xdee.asignment.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xdee.asignment.R;
import com.xdee.asignment.model.SanPham;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<SanPham> productList;
    private OnProductActionListener listener;

    public interface OnProductActionListener {
        void onEditProduct(SanPham sanPham);
        void onDeleteProduct(SanPham sanPham);
    }

    public ProductAdapter(List<SanPham> productList, OnProductActionListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        SanPham sanPham = productList.get(position);
        holder.bind(sanPham);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void updateData(List<SanPham> newProductList) {
        this.productList = newProductList;
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private TextView productNameText;
        private TextView priceQuantityText;
        private TextView editButton;
        private TextView deleteButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productNameText = itemView.findViewById(R.id.productNameText);
            priceQuantityText = itemView.findViewById(R.id.priceQuantityText);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(SanPham sanPham) {
            productNameText.setText(sanPham.getName());
            
            // Format price and quantity
            String priceQuantity = String.format(Locale.getDefault(), 
                "%.0f VNĐ - SL: %d", sanPham.getPrice(), sanPham.getQuantity());
            priceQuantityText.setText(priceQuantity);

            // Set click listeners
            editButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditProduct(sanPham);
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteProduct(sanPham);
                }
            });
        }
    }
}


