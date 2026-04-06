package com.example.pixcribe.ui.common;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pixcribe.R;
import com.example.pixcribe.data.model.Caption;
import java.util.List;

public class CaptionAdapter extends RecyclerView.Adapter<CaptionAdapter.ViewHolder> {

    public interface OnCaptionClickListener {
        void onCaptionClick(Caption caption);
    }

    private final List<Caption> captions;
    private final OnCaptionClickListener listener;

    public CaptionAdapter(List<Caption> captions, OnCaptionClickListener listener) {
        this.captions = captions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_caption, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Caption caption = captions.get(position);

        holder.tvCaptionText.setText(caption.getText());
        holder.tvCategory.setText(caption.getCategoryDisplayName());
        holder.tvNumber.setText(String.valueOf(position + 1));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(40f);
        bg.setColor(caption.getCategoryColor());
        holder.tvCategory.setBackground(bg);

        holder.card.setOnClickListener(v -> listener.onCaptionClick(caption));

        holder.card.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                holder.card.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                holder.card.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
            }
            return false;
        });
    }

    @Override
    public int getItemCount() { return captions.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvCaptionText, tvCategory, tvNumber;

        ViewHolder(View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardCaption);
            tvCaptionText = itemView.findViewById(R.id.tvCaptionText);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvNumber = itemView.findViewById(R.id.tvNumber);
        }
    }
}