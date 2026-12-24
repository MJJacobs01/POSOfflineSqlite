package com.lupawktu.possqlite;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.lupawktu.possqlite.PublicMethod.SessionLogin;
import com.lupawktu.possqlite.user.UserProses;
import com.lupawktu.possqlite.db.DBApps;
import com.lupawktu.possqlite.reponse.ResponseModel;
import com.lupawktu.possqlite.reponse.ResponseView;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener, ResponseView {
    Button login;
    Button register;

    EditText username;
    EditText password;

    private DBApps dbApps = new DBApps(this);
    private UserProses proses = new UserProses(this);

    SessionLogin sessionLogin;
    boolean is_logged_in = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        login = findViewById(R.id.login);
        register = findViewById(R.id.register);
        username = findViewById(R.id.username);
        password = findViewById(R.id.password);

        sessionLogin = new SessionLogin(this);
        if(is_logged_in == sessionLogin.isLoggedIn()){
            successLogin(sessionLogin.getUserDetails().get(SessionLogin.KEY_USERNAME), dbApps);
        }

        login.setOnClickListener(this);
        register.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        // if/else instead of switch(R.id.*): AGP 9 generates non-final R
        // fields (the android.nonFinalResIds opt-out is deprecated), so
        // R.id.* is not a compile-time constant for case labels.
        int id = view.getId();
        if (id == R.id.login) {
            String _username = username.getText().toString();
            String _password = password.getText().toString();

            if (!TextUtils.isEmpty(_username) && !TextUtils.isEmpty(_password)) {
                proses.checkLoginUser(_username, _password, dbApps);
            } else {
                Toast.makeText(this,"Please check your username / password.", Toast.LENGTH_LONG).show();
            }
        } else if (id == R.id.register) {
            Intent a = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(a);
        }
    }

    @Override
    public void success(ResponseModel model) {
//        success login
        sessionLogin.createLoginSession(username.getText().toString(), null);
        successLogin(username.getText().toString(), dbApps);
    }

    private void successLogin(String username, DBApps dbApps) {
        int haveStore = proses.checkStore(username, dbApps);
        if ( haveStore > 0 ){
            Intent a = new Intent(LoginActivity.this, MainMenu.class);
            a.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(a);
            finish();
        } else {
            Intent a = new Intent(LoginActivity.this, CreateNewStore.class);
            a.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(a);
            finish();
        }
    }

    @Override
    public void failure(ResponseModel model) {
        Toast.makeText(this, model.getPesan() + " Login Failed. Please check username / password..", Toast.LENGTH_SHORT).show();
    }
}
