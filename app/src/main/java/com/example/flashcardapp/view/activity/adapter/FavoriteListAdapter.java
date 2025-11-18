package com.example.flashcardapp.view.activity.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Switch;
import android.widget.TextView;
import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.FavoriteController;
import com.example.flashcardapp.model.Flashcard;
import java.util.List;

public class FavoriteListAdapter extends BaseAdapter {
    private Context context;
    private List<Flashcard> list;
    private FavoriteController controller;

    public FavoriteListAdapter(Context context, List<Flashcard> list, FavoriteController controller) {
        this.context = context;
        this.list = list;
        this.controller = controller;
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int i) { return list.get(i); }

    @Override
    public long getItemId(int i) { return list.get(i).getId(); }

    @Override
    public View getView(int i, View convertView, ViewGroup parent) {
        if (convertView == null)
            convertView = LayoutInflater.from(context).inflate(R.layout.item_favorite_card, parent, false);

        Flashcard card = list.get(i);
        TextView txtFront = convertView.findViewById(R.id.txtFront);
        TextView txtBack = convertView.findViewById(R.id.txtBack);
        Switch swFavorite = convertView.findViewById(R.id.swFavorite);

        txtFront.setText(card.getFrontText());
        txtBack.setText(card.getBackText());
        swFavorite.setChecked(true);

        swFavorite.setOnCheckedChangeListener((buttonView, isChecked) -> {
            controller.toggleFavorite(card.getId(), isChecked);
        });

        return convertView;
    }
}
