package com.xdee.asignment.fragment;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.xdee.asignment.R;
import com.xdee.asignment.adapter.ProductAdapter;
import com.xdee.asignment.database.DatabaseHelper;
import com.xdee.asignment.model.SanPham;

import java.util.ArrayList;
import java.util.List;

public class ProductListFragment extends Fragment implements ProductAdapter.OnProductActionListener {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<SanPham> productList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_list, container, false);
        
        // Initialize database helper
        databaseHelper = new DatabaseHelper(requireContext());

        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Initialize product list and adapter
        productList = new ArrayList<>();
        adapter = new ProductAdapter(productList, this);
        recyclerView.setAdapter(adapter);

        // Load products from database
        loadProducts();

        // Set up Floating Action Button
        FloatingActionButton fab = view.findViewById(R.id.fabAddProduct);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddProductDialog();
            }
        });

        return view;
    }

    private void loadProducts() {
        productList.clear();
        productList.addAll(databaseHelper.getAllProducts());
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEditProduct(SanPham sanPham) {
        showEditProductDialog(sanPham);
    }

    @Override
    public void onDeleteProduct(SanPham sanPham) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Thông báo")
                .setMessage("Bạn có muốn xóa sản phẩm '" + sanPham.getName() + "'?")
                .setPositiveButton("ĐỒNG Ý", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (databaseHelper.deleteProduct(sanPham.getId())) {
                            Toast.makeText(requireContext(), "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                            loadProducts(); // Refresh the list
                        } else {
                            Toast.makeText(requireContext(), "Lỗi khi xóa sản phẩm", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("KHÔNG", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    private void showAddProductDialog() {
        // Create dialog view
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_product, null);
        
        // Get references to EditText fields
        EditText productNameEditText = dialogView.findViewById(R.id.productNameEditText);
        EditText priceEditText = dialogView.findViewById(R.id.priceEditText);
        EditText quantityEditText = dialogView.findViewById(R.id.quantityEditText);
        
        // Create and show dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("THÊM SẢN PHẨM")
                .setPositiveButton("THÊM", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Get input values
                        String productName = productNameEditText.getText().toString().trim();
                        String priceStr = priceEditText.getText().toString().trim();
                        String quantityStr = quantityEditText.getText().toString().trim();
                        
                        // Validate inputs
                        if (productName.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
                            Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        
                        try {
                            double price = Double.parseDouble(priceStr);
                            int quantity = Integer.parseInt(quantityStr);
                            
                            if (price <= 0 || quantity <= 0) {
                                Toast.makeText(requireContext(), "Giá và số lượng phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            
                            // Create new product
                            SanPham newProduct = new SanPham();
                            newProduct.setName(productName);
                            newProduct.setPrice(price);
                            newProduct.setQuantity(quantity);
                            
                            // Add to database
                            boolean result = databaseHelper.addProduct(newProduct);
                            if (result) {
                                Toast.makeText(requireContext(), "Đã thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                                loadProducts(); // Refresh the list
                            } else {
                                Toast.makeText(requireContext(), "Lỗi khi thêm sản phẩm", Toast.LENGTH_SHORT).show();
                            }
                            
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "Giá và số lượng phải là số hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("HỦY", null);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showEditProductDialog(SanPham sanPham) {
        // Create dialog view
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_product, null);
        
        // Get references to EditText fields
        EditText productNameEditText = dialogView.findViewById(R.id.productNameEditText);
        EditText priceEditText = dialogView.findViewById(R.id.priceEditText);
        EditText quantityEditText = dialogView.findViewById(R.id.quantityEditText);
        
        // Pre-fill the fields with existing product data
        productNameEditText.setText(sanPham.getName());
        priceEditText.setText(String.valueOf(sanPham.getPrice()));
        quantityEditText.setText(String.valueOf(sanPham.getQuantity()));
        
        // Create and show dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("CHỈNH SỬA SẢN PHẨM")
                .setPositiveButton("CẬP NHẬT", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Get input values
                        String productName = productNameEditText.getText().toString().trim();
                        String priceStr = priceEditText.getText().toString().trim();
                        String quantityStr = quantityEditText.getText().toString().trim();
                        
                        // Validate inputs
                        if (productName.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
                            Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        
                        try {
                            double price = Double.parseDouble(priceStr);
                            int quantity = Integer.parseInt(quantityStr);
                            
                            if (price <= 0 || quantity <= 0) {
                                Toast.makeText(requireContext(), "Giá và số lượng phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            
                            // Update product with new values
                            sanPham.setName(productName);
                            sanPham.setPrice(price);
                            sanPham.setQuantity(quantity);
                            
                            // Update in database
                            boolean result = databaseHelper.updateProduct(sanPham);
                            if (result) {
                                Toast.makeText(requireContext(), "Đã cập nhật sản phẩm thành công", Toast.LENGTH_SHORT).show();
                                loadProducts(); // Refresh the list
                            } else {
                                Toast.makeText(requireContext(), "Lỗi khi cập nhật sản phẩm", Toast.LENGTH_SHORT).show();
                            }
                            
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "Giá và số lượng phải là số hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("HỦY", null);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
