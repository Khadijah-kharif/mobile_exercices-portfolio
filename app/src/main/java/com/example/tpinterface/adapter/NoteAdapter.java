package com.example.tpinterface.adapter;

import android.content.Context;
import android.view.*;
        import android.widget.*;

        import com.example.tpinterface.R;
import com.example.tpinterface.model.Note;

import java.util.ArrayList;

public class NoteAdapter extends BaseAdapter {

    Context context;
    ArrayList<Note> notes;

    public NoteAdapter(Context context, ArrayList<Note> notes) {
        this.context = context;
        this.notes = notes;
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Object getItem(int i) {
        return notes.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup parent) {

        if(view == null)
            view = LayoutInflater.from(context)
                    .inflate(R.layout.item_note,parent,false);

        TextView matiere = view.findViewById(R.id.txtMatiere);
        TextView score = view.findViewById(R.id.txtScore);
        ImageView icon = view.findViewById(R.id.icon);

        Note n = notes.get(i);

        matiere.setText(n.getMatiere());
        score.setText(String.valueOf(n.getScore()));

        if(n.getScore() >= 10)
            icon.setImageResource(R.drawable.ic_like);
        else
            icon.setImageResource(R.drawable.ic_dislike);

        return view;
    }
}