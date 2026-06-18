package com.example.popeyesclone.adapter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.Coupon;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VoucherAdapter extends RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder> {

    private final List<Coupon> coupons;

    public VoucherAdapter(List<Coupon> coupons) {
        this.coupons = coupons;
    }

    @NonNull
    @Override
    public VoucherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_voucher, parent, false);
        return new VoucherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherViewHolder holder, int position) {
        Coupon coupon = coupons.get(position);

        // Format HTML for Code
        String htmlCode = "MÃ: <font color=\"#F97316\">" + coupon.getCode() + "</font>";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            holder.codeText.setText(Html.fromHtml(htmlCode, Html.FROM_HTML_MODE_LEGACY));
        } else {
            holder.codeText.setText(Html.fromHtml(htmlCode));
        }

        // Description visibility
        String desc = coupon.getDescription();
        if (desc != null && !desc.trim().isEmpty()) {
            holder.descriptionText.setText(desc);
            holder.descriptionText.setVisibility(View.VISIBLE);
        } else {
            holder.descriptionText.setVisibility(View.GONE);
        }

        // Expiry date parse & display
        parseAndSetExpiry(holder, coupon);

        // Copy button action
        holder.copyButton.setOnClickListener(v -> {
            Context context = v.getContext();
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("PopeyesVoucher", coupon.getCode());
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(context, "Đã sao chép mã " + coupon.getCode(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseAndSetExpiry(VoucherViewHolder holder, Coupon coupon) {
        String endDateStr = coupon.getEndDate();
        if (endDateStr == null || endDateStr.trim().isEmpty()) {
            holder.expiryText.setText("HSD: Không xác định");
            holder.expiryText.setTextColor(Color.parseColor("#757575"));
            holder.expiryIcon.setColorFilter(Color.parseColor("#757575"));
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date endDate = null;
        try {
            endDate = sdf.parse(endDateStr);
        } catch (Exception e) {
            try {
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                sdf2.setTimeZone(TimeZone.getTimeZone("UTC"));
                endDate = sdf2.parse(endDateStr);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        if (endDate != null) {
            Date now = new Date();
            if (now.after(endDate)) {
                // Expired state
                holder.expiryText.setText("Đã hết hạn");
                holder.expiryText.setTextColor(Color.parseColor("#E53935")); // Red
                holder.expiryIcon.setColorFilter(Color.parseColor("#E53935"));
            } else {
                // Active state
                long diffMs = endDate.getTime() - now.getTime();
                long diffDays = diffMs / (1000 * 60 * 60 * 24);
                
                // If diffDays rounds to 0 but it's not expired yet, we can show 0 days or 1 day
                if (diffDays <= 0) {
                    holder.expiryText.setText("HSD: Hết hạn hôm nay");
                } else {
                    holder.expiryText.setText("HSD: Còn " + diffDays + " ngày");
                }
                holder.expiryText.setTextColor(Color.parseColor("#757575")); // Gray
                holder.expiryIcon.setColorFilter(Color.parseColor("#757575"));
            }
        } else {
            holder.expiryText.setText("HSD: Không xác định");
            holder.expiryText.setTextColor(Color.parseColor("#757575"));
            holder.expiryIcon.setColorFilter(Color.parseColor("#757575"));
        }
    }

    @Override
    public int getItemCount() {
        return coupons != null ? coupons.size() : 0;
    }

    static class VoucherViewHolder extends RecyclerView.ViewHolder {
        TextView codeText;
        ImageView copyButton;
        TextView descriptionText;
        TextView expiryText;
        ImageView expiryIcon;

        public VoucherViewHolder(@NonNull View itemView) {
            super(itemView);
            codeText = itemView.findViewById(R.id.item_voucher_code);
            copyButton = itemView.findViewById(R.id.item_voucher_copy_button);
            descriptionText = itemView.findViewById(R.id.item_voucher_description);
            expiryText = itemView.findViewById(R.id.item_voucher_expiry_text);
            expiryIcon = itemView.findViewById(R.id.item_voucher_expiry_icon);
        }
    }
}
