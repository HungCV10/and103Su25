package com.example.and103su25;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


import com.example.and103su25.adapter.UserAdapter;
import com.example.and103su25.handle.Item_User_handle;
import com.example.and103su25.models.Response;
import com.example.and103su25.models.User;
import com.example.and103su25.services.HttpRequest;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private List<User> userList;
    private HttpRequest httpRequest;
    private Button btnAddUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        btnAddUser = findViewById(R.id.btnAddUser);

        // khởi tạo httprequest
        httpRequest = new HttpRequest();
        // khởi tạo recycleview
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // khởi tạo danh sách user và apdater
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(this, (ArrayList<User>) userList, new Item_User_handle() {
            @Override
            public void onEdit(int position) {
                showDialog(userList.get(position), position);

            }
            @Override
            public void onDelete(int position) {
                deleteUser(userList.get(position).getId(), position);
            }
        });

        recyclerView.setAdapter(userAdapter);

        fetchUserList();

        // Nút thêm user

        btnAddUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("apiThem", "ok them ");
                showDialog(null, -1);
            }
        });
    }

        private  void fetchUserList(){
        // gọi api bằng http request
            Call<Response<ArrayList<User>>> call = httpRequest.callApi().getListUser();
            // gọi api bất đồng bộ
            call.enqueue(new Callback<Response<ArrayList<User>>>() {
                @Override
                public void onResponse(Call<Response<ArrayList<User>>> call, retrofit2.Response<Response<ArrayList<User>>> response) {
                    if(response.isSuccessful() && response.body()!=null){
                        Response<ArrayList<User>> apiRespose = response.body();
                        Log.d("API_RESPONSE", "dữ liệu: " + apiRespose.getData());
                        if(apiRespose.getStatus() == 200){
                            userList.clear();
                            userList.addAll(apiRespose.getData());
                            userAdapter.notifyDataSetChanged();
                        }else{
                            Toast.makeText(MainActivity.this, "Lỗi: "+ apiRespose.getMessenger(), Toast.LENGTH_LONG).show();
                        }

                    }else {
                        Toast.makeText(MainActivity.this, "Lỗi tải dữ liệu ", Toast.LENGTH_LONG).show();

                    }
                }

                @Override
                public void onFailure(Call<Response<ArrayList<User>>> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Lỗi " + t.getMessage(), Toast.LENGTH_LONG).show();

                }
            });
    }

    // delete
        private void deleteUser (String id, int position){
            Call<Response<Void>> call = httpRequest.callApi().deleteUser(id);
            call.enqueue(new Callback<Response<Void>>() {
                   @Override
                public void onResponse(Call<Response<Void>> call, retrofit2.Response<Response<Void>> response) {
                    if(response.isSuccessful()&& response.body()!=null){
                        Response<Void> apiResponse = response.body();
                        if(apiResponse.getStatus()==200){
                            fetchUserList();
                            Toast.makeText(MainActivity.this, "xoas thanh cong", Toast.LENGTH_LONG).show();
                        }else{
                            Toast.makeText(MainActivity.this, "loi: "+ apiResponse.getMessenger(), Toast.LENGTH_LONG).show();
                        }
                    }else {
                        Toast.makeText(MainActivity.this, "loi xoa du lieu ", Toast.LENGTH_LONG).show();

                    }
                }

                @Override
                public void onFailure(Call<Response<Void>> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Error "+t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

    private void addUser(User user){
        Call<Response<User>> call = httpRequest.callApi().addUser(user);
        call.enqueue(new Callback<Response<User>>() {
            @Override
            public void onResponse(Call<Response<User>> call, retrofit2.Response<Response<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Response<User> apiResponse = response.body();
                    if (apiResponse.getStatus() == 200) {
                        fetchUserList();
                        Toast.makeText(MainActivity.this, "thêm thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Lỗi: " + apiResponse.getMessenger(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Lỗi thêm user", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Response<User>> call, Throwable t) {

            }
        });
    }
    private void showDialog(User user, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user, null);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText edusername = dialogView.findViewById(R.id.etUsername);
        EditText edpassword = dialogView.findViewById(R.id.etPassword);
        EditText edage = dialogView.findViewById(R.id.etAge);
        EditText edaddress = dialogView.findViewById(R.id.edAddress);
        EditText edimage = dialogView.findViewById(R.id.edImage);

        Button btnSave = dialogView.findViewById(R.id.btnSave);

        // dữ liệu nếu là sửa
        if (user != null) {
            edusername.setText(user.getUsername() != null ? user.getUsername() : "");
            edpassword.setText(user.getPassword() != null ? user.getPassword() : "");
            edage.setText(String.valueOf(user.getAge()));
            edaddress.setText(user.getAddress() != null ? user.getAddress() : "");
            edimage.setText(user.getImage() != null ? user.getImage() : "");
        }
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = edusername.getText().toString().trim();
                String password = edpassword.getText().toString().trim();
                String ageStr = edage.getText().toString().trim();
                String address = edaddress.getText().toString().trim();
                String image = edimage.getText().toString().trim();
                int age = Integer.parseInt(ageStr);
                // đối tượng user
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPassword(password);
                newUser.setAge(age);
                newUser.setAddress(address);
                newUser.setImage(image);
                // gọi hàm
                if (user == null) {
                    // Thêm user mới
                    addUser(newUser);
                    Log.d("addUser", "user đã tạo");
                } else {
                    // Cập nhật user
                    newUser.setId(user.getId());
                    updateUser(newUser, position);
                }
                dialog.dismiss();
            }
        });
        dialog.show();
        Log.d("Dialog", "Dialog đã tạo");
    }

    private void updateUser(User user, int position) {
        Call<Response<User>> call = httpRequest.callApi().updateUser(user.getId(), user);
        call.enqueue(new Callback<Response<User>>() {
            @Override
            public void onResponse(Call<Response<User>> call, retrofit2.Response<Response<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Response<User> apiResponse = response.body();
                    Log.d("apiEdit", "dữ liệu: "+apiResponse.toString());
                    if (apiResponse.getStatus() == 200) {
                        fetchUserList();
                        Toast.makeText(MainActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Lỗi: " + apiResponse.getMessenger(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Lỗi cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Response<User>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}