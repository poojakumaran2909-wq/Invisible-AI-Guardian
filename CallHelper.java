package com.leadingedge.womensafety;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class CallHelper {

    public static void callParent(Context context) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:9843720916"));
        context.startActivity(intent);
    }
}
