// Hoang Tran Tran - N01613506
package hoangtran.tran.n01613506.lab12;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class HT44Fragment extends Fragment {
    private EditText phoneEditText, messageEditText;
    private String phoneNumber, message;

    private ActivityResultLauncher<String> smsPermissionLauncher;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.htt44_fragment, container, false);

        phoneEditText = view.findViewById(R.id.hoa_editTextPhone);
        messageEditText = view.findViewById(R.id.hoa_editTextMessage);
        Button sendButton = view.findViewById(R.id.hoa_sendButton);

        smsPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        sendSMS(phoneNumber, message);
                    } else {
                        Toast.makeText(getContext(), R.string.permission_denied_to_send_sms, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        sendButton.setOnClickListener(v -> {
            phoneNumber = phoneEditText.getText().toString();
            message = messageEditText.getText().toString();

            if (TextUtils.isEmpty(phoneNumber)) {
                phoneEditText.setError(getString(R.string.can_not_be_empty));
                return;
            } else if (phoneNumber.length() < 10) {
                phoneEditText.setError(getString(R.string.must_be_10_digits));
                return;
            }

            if (TextUtils.isEmpty(message)) {
                messageEditText.setError(getString(R.string.can_not_be_empty));
                return;
            }

            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
            } else {
                sendSMS(phoneNumber, message);
            }
        });

        return view;
    }

    private void sendSMS(String phone, String msg) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            PendingIntent sentPI = PendingIntent.getBroadcast(getContext(), 0, new Intent(getString(R.string.sms_sent)), PendingIntent.FLAG_IMMUTABLE);
            PendingIntent deliveredPI = PendingIntent.getBroadcast(getContext(), 0, new Intent(getString(R.string.sms_delivered)), PendingIntent.FLAG_IMMUTABLE);
            smsManager.sendTextMessage(phone, null, msg, sentPI, deliveredPI);
            Toast.makeText(getContext(), R.string.sms_sent_successfully, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), getString(R.string.sms_failed) + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}