package com.smishguard.app.ui;

import android.graphics.Color;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.smishguard.app.R;
import com.smishguard.app.database.SmsMessage;
import java.text.SimpleDateFormat;
import java.util.*;

public class SmsAdapter extends RecyclerView.Adapter<SmsAdapter.VH> {

    public interface OnClickListener     { void onClick(SmsMessage m); }
    public interface OnSelectionChanged  { void onChanged(int count); }

    private List<SmsMessage> data = new ArrayList<>();
    private boolean isFraudList;
    private boolean elderMode;
    private final OnClickListener onClick;
    private OnSelectionChanged onSelectionChanged;

    private final Set<Integer> selectedIds = new HashSet<>();
    private boolean selectionMode = false;

    private static final int TYPE_NORMAL = 0;
    private static final int TYPE_ELDER  = 1;

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM · HH:mm", Locale.getDefault());

    public SmsAdapter(List<SmsMessage> data, boolean isFraudList, boolean elderMode,
                      OnClickListener onClick) {
        this.data        = data != null ? data : new ArrayList<>();
        this.isFraudList = isFraudList;
        this.elderMode   = elderMode;
        this.onClick     = onClick;
    }

    public void setOnSelectionChanged(OnSelectionChanged cb) { this.onSelectionChanged = cb; }

    public void updateData(List<SmsMessage> d, boolean fraud, boolean elder) {
        // Exit selection mode when data changes
        selectedIds.clear();
        selectionMode = false;
        this.data        = d != null ? d : new ArrayList<>();
        this.isFraudList = fraud;
        this.elderMode   = elder;
        notifyDataSetChanged();
        if (onSelectionChanged != null) onSelectionChanged.onChanged(0);
    }

    // ── Selection API ─────────────────────────────────────────────────────────
    public boolean isInSelectionMode() { return selectionMode; }

    public List<Integer> getSelectedIds() { return new ArrayList<>(selectedIds); }

    public void clearSelection() {
        selectedIds.clear();
        selectionMode = false;
        notifyDataSetChanged();
        if (onSelectionChanged != null) onSelectionChanged.onChanged(0);
    }

    private void toggleSelection(int messageId, int position) {
        if (selectedIds.contains(messageId)) {
            selectedIds.remove(messageId);
        } else {
            selectedIds.add(messageId);
        }
        if (selectedIds.isEmpty()) {
            selectionMode = false;
        }
        notifyItemChanged(position);
        if (onSelectionChanged != null) onSelectionChanged.onChanged(selectedIds.size());
    }

    private void startSelectionMode(int messageId, int position) {
        selectionMode = true;
        selectedIds.add(messageId);
        notifyItemChanged(position);
        if (onSelectionChanged != null) onSelectionChanged.onChanged(selectedIds.size());
    }

    // ── Adapter boilerplate ───────────────────────────────────────────────────
    @Override public int getItemViewType(int pos) { return elderMode ? TYPE_ELDER : TYPE_NORMAL; }
    @Override public int getItemCount() { return data.size(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (viewType == TYPE_ELDER) ? R.layout.item_sms_elder : R.layout.item_sms;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        SmsMessage m = data.get(position);
        boolean selected = selectedIds.contains(m.id);

        // Avatar
        boolean isNumeric = m.sender != null && m.sender.matches("\\+?\\d[\\d\\s\\-]+");
        h.tvAvatar.setText(selected ? "" : (isNumeric ? "📱" : "👤"));

        // Background: selected state overrides normal/fraud
        if (selected) {
            h.itemView.setBackgroundResource(R.drawable.card_bg_selected);
            h.tvSender.setTextColor(Color.parseColor("#6C63FF"));
            h.tvMessage.setTextColor(Color.parseColor("#7A7F9A"));
            h.fraudRow.setVisibility(View.GONE);
        } else if (m.isFraud) {
            h.itemView.setBackgroundColor(Color.parseColor("#2D1A22"));
            h.tvSender.setTextColor(Color.parseColor("#FF4D6A"));
            h.tvMessage.setTextColor(Color.parseColor("#A0667A"));
            int pct = (int)(m.fraudProbability * 100);
            h.fraudRow.setVisibility(View.VISIBLE);
            h.tvStatus.setText("Riesgo: " + pct + "%");
        } else {
            h.itemView.setBackgroundResource(R.drawable.card_bg_normal);
            h.tvSender.setTextColor(Color.parseColor("#ECEDF5"));
            h.tvMessage.setTextColor(Color.parseColor("#7A7F9A"));
            h.fraudRow.setVisibility(View.GONE);
        }

        h.tvSender.setText(selected ? "✓  " + (m.sender != null ? m.sender : "?")
                : (m.sender != null ? m.sender : "Desconocido"));
        h.tvMessage.setText(m.message != null ? m.message : "");
        h.tvTime.setText(sdf.format(new Date(m.timestamp)));
        h.unreadDot.setVisibility(m.isRead ? View.GONE : View.VISIBLE);

        h.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                toggleSelection(m.id, h.getAdapterPosition());
            } else {
                if (onClick != null) onClick.onClick(m);
            }
        });

        h.itemView.setOnLongClickListener(v -> {
            if (!selectionMode) {
                startSelectionMode(m.id, h.getAdapterPosition());
            } else {
                toggleSelection(m.id, h.getAdapterPosition());
            }
            return true;
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvSender, tvMessage, tvTime, tvStatus, tvSenderBadge;
        View unreadDot, fraudRow;
        VH(@NonNull View v) {
            super(v);
            tvAvatar      = v.findViewById(R.id.tvAvatar);
            tvSender      = v.findViewById(R.id.tvSender);
            tvMessage     = v.findViewById(R.id.tvMessage);
            tvTime        = v.findViewById(R.id.tvTime);
            tvStatus      = v.findViewById(R.id.tvStatus);
            tvSenderBadge = v.findViewById(R.id.tvSenderBadge);
            unreadDot     = v.findViewById(R.id.unreadDot);
            fraudRow      = v.findViewById(R.id.fraudRow);
        }
    }
}
