package com.newtube.mobile.license;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import com.liskovsoft.smartyoutubetv2.tv.R;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * TuanTube license: 30 days of free use from first launch, then a key unlocks the app for good.
 * Only SHA-256 hashes of the keys are stored in the app, never the keys themselves.
 */
public final class LicenseGate {

    private static final String PREFS = "tuantobe_license";
    private static final String KEY_FIRST_RUN = "first_run_ms";
    private static final String KEY_ACTIVATED = "activated_hash";
    private static final long TRIAL_MS = 30L * 24 * 60 * 60 * 1000;

    private static final String[] VALID_HASHES = {
        "82f09319c8dbc0ba00eea74496bb75f37fea3f04db421bc6e5bf641c09aef0ef",
        "eebc1b32dfb480c4bc19f58e0d29473391e07bffcd21b910b1cde3d139c02fad",
        "0004f49a0b6b6e3345f3848a3c0c1fa55e903151b108939846672c72bd6fc65e",
        "4b9aa706d15b8f2e13fa38b0a0bab680d00a17c10697de84dfbbfb44efa0345e",
        "68ad45273a02041c469d3dad2f640ffd50724b032f168f705adc9939bc4dc440",
        "3d1c411b2d840e87efda29eae8097e340f44a4800faf63b20476e3f4cbb9c7b5",
        "059928d10bcb4b3e242d395e13f65dc6f8ba3a64820101d30aa49b31a743af40",
        "875e8c8d48a8822994a163764fa2648e0b0c65109599f7f531d4a6231acc7f8f",
        "6a4d8f052355ded2930c757bc70df67059f2a65b1cac47e7e8112b6701ae96d9",
        "ea7dd97c4dde5c4a7840157d464314415abdc4b121c6d9d12a49a72147054517",
        "7914ffc83bfce78127507e37b1636080a0c68325205da9a2dccb1fdad3d44fa1",
        "c01316712e60ab86a16f5aa215c1f74a60a5f1dc53a662b5e7aa77d00e683e07",
        "eeb43c25315a25689e34899ee947d582764f503d873c429d394742dd82599cb3",
        "adfe75f218f81832873e85104e200ee2e8574273741131d17631678102b386d8",
        "15b0f0f01f4dc7cb8e5111d51e831ed49d99b8e32d29169ba636178ad4152102",
        "8bafe6487588ee208d38b1675c11c21e01f347250b0e0ad9663d5f2a8fa5cbbd",
        "564d75d2961bb1f22798a0885d43c1bfe70fd271d4cda969953de4facd6bce1e",
        "24be666b314f65d170cde50c59a26437533a9c8f9a44c0eee6c70e01cef6d1fb",
        "68ed9ed51d22695f1f6ee55e3900d0e73be7e2c48c2f6b14fb73b84a932ded88",
        "2707efbc43c7c0b3ae70a1f4fa037d348c12109eaee73287d67ca899355978b5",
        "15a57fc411ec1f3d7969b1494d0dfd0df5063a4a7efc8df094e71c5032a20a2d",
        "ece51aa303c2b850ed46313dfc3452bf590be2d58edf59baf5b8019a7a930951",
        "16dcc75d69a4fba13045d8938af2f1918125ad35a0b9ff2481074986c7215acf",
        "3abdfa5c8b4bb1c802bc6dbf52f98d1b94869b7b0c2591b7b5e50c1a074ecf88",
        "459ce5ad1f56ca7a8dbbc0928a05dd0489a727ad1afb2415dd5d272be64afc68",
        "8d80d104d8f6cb950cbc56a8347c5a1de1edc563302a131c83ded68e10b48bd0",
        "911dba0156fac51e05a31790710767929394cd2f48af25863c8b5b6284f6c7c2",
        "f739cdac88f911fd9e3254f2a01d8af3008f24a6281c1d5781beb6149385bfb6",
        "277824697beb53be763e63f21d0e66b3381754f528db06e2f0bfdc243f2b7fee",
        "4ea393e22253940aa4b7f82616ebc7a778d29deb3a29f52bd491c5f50af59ad3",
        "97862c9435cf71e9e01e3e4a0d63d4c74a8d178654db70110bcc8120a68cdff8",
        "f576e746c6f0d1d2d92f63b9d7f5ce033f8b074fc82174f12dd72849e092f908",
        "b4cb5221a1624ebf7320398e3df8ba0619d68d210e006086bac31f2c0e26f52c",
        "e9e648508416252ac14f0a9f67e03642a51c7c00bf66e115468b79e5eecefdda",
        "efa1b0556b20ac8622464984facac4cf8165590745c50b10bb1b920378eea3bb",
        "3798def45bebf71ffb90680633af894274b03b0866639c4e9ec3daa2cfdc6b3f",
        "712aea59eb79f49e030145317dd88fc72c96e672e7b400495739ed1a9722cecb",
        "2a7239a7bed6aeb759fa69bc636501c738ef27d9d234d04e21ce0b282884e471",
        "621fc0120669e9152dd7bfc608f172538700cf790f5ec2030312eb91bd1a082c",
        "e1e23034db357ca1f2367a663f5a6a60429847305508eeea557f7291b9c88a39",
        "674d1a48b5f274d7994ce48d5d4d8a16145713c8c1b1d4887691ec3c99ff0651",
        "fd6689cf07fa510749efb62c658c306dc741a2b533f49f198387b04e8f896c01",
        "12c6dda0103d1a6077cdbf31ccf2ff85a9df281612f84e53bc81d98113ff928b",
        "c978804e25cd1f29d2ec0a5d9a94d68cb5faa73d6b8a5d0879c292e9ebc9d5ed",
        "77fa4e13827240dc49627338c39943806314e6fe766dec0b57f83ef83ee7ae89",
        "85fa5ef6a6ba8d39663c38c121a8524cbe0d425101de439a0515ad4ba4b6e5e6",
        "0c905a6782ba6d52475421b092613a3b843546e7725e46410c337f5fa5cb306d",
        "a0cc4fae6b243cb8eee5ce580c8684a0d15d837368c1f7d7e490f75d158ab310",
        "9747bfc1d4b6069fff4d814c2e952bcb913050c6d70ac44881b1edafe2b755e7",
        "042593f9c13f89b3a82b2b0f4bbe18c6f40e307622856b782c13d95ac6416b14"
    };

    private static WeakReference<AlertDialog> sDialog;

    private LicenseGate() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format(Locale.ROOT, "%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static boolean isValidHash(String hash) {
        for (String h : VALID_HASHES) {
            if (h.equals(hash)) return true;
        }
        return false;
    }

    /** True once a valid key has been entered on this device. */
    public static boolean isActivated(Context context) {
        String stored = prefs(context).getString(KEY_ACTIVATED, "");
        return !stored.isEmpty() && isValidHash(stored);
    }

    /** True while the 30-day trial is still running (starts at the first launch). */
    public static boolean isTrialActive(Context context) {
        SharedPreferences p = prefs(context);
        long now = System.currentTimeMillis();
        long first = p.getLong(KEY_FIRST_RUN, 0L);
        if (first == 0L) {
            p.edit().putLong(KEY_FIRST_RUN, now).apply();
            return true;
        }
        return now - first < TRIAL_MS;
    }

    public static boolean canUse(Context context) {
        return isActivated(context) || isTrialActive(context);
    }

    /** Checks the key and, if valid, unlocks the app permanently on this device. */
    public static boolean activate(Context context, String input) {
        if (input == null) return false;
        String normalized = input.trim().toUpperCase(Locale.ROOT);
        String hash = sha256(normalized);
        if (!isValidHash(hash)) return false;
        prefs(context).edit().putString(KEY_ACTIVATED, hash).apply();
        return true;
    }

    /** Shows a blocking key dialog when the trial is over and the app is not activated. */
    public static void showLockIfNeeded(final Activity activity) {
        if (activity == null || activity.isFinishing() || canUse(activity)) return;
        AlertDialog shown = sDialog != null ? sDialog.get() : null;
        if (shown != null && shown.isShowing()) return;

        final EditText input = new EditText(activity);
        input.setHint(activity.getString(R.string.license_hint));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setSingleLine(true);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(R.string.license_title)
                .setMessage(R.string.license_message)
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(R.string.license_activate, null)
                .setNegativeButton(R.string.license_exit, (d, w) -> activity.finishAffinity())
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (activate(activity, input.getText().toString())) {
                Toast.makeText(activity, R.string.license_ok, Toast.LENGTH_LONG).show();
                dialog.dismiss();
            } else {
                Toast.makeText(activity, R.string.license_wrong, Toast.LENGTH_SHORT).show();
            }
        }));
        sDialog = new WeakReference<>(dialog);
        dialog.show();
    }
}
