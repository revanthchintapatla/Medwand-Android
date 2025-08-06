package com.medwand.clientapp.ui.fragments.remoteexam.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.databinding.LayoutChatMessageBinding;

import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 11/10/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ChatRecyclerViewAdapter extends RecyclerView.Adapter<ChatRecyclerViewAdapter.ChatViewHolder>{
    private List<IceLinkMessage> dataSet;

    public ChatRecyclerViewAdapter(List<IceLinkMessage> dataSet) {
        this.dataSet = dataSet;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutChatMessageBinding layoutChatMessageBinding = LayoutChatMessageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        ChatViewHolder chatViewHolder = new ChatViewHolder(layoutChatMessageBinding);
        return chatViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        holder.layoutChatMessageBinding.setMessage(dataSet.get(position));
    }

    @Override
    public int getItemCount() {
        return dataSet.size();
    }

    // Provide a reference to the views for each data item
    // Complex data items may need more than one view per item, and
    // you provide access to all the views for a data item in a view holder
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        LayoutChatMessageBinding layoutChatMessageBinding;
        public ChatViewHolder(LayoutChatMessageBinding layoutChatMessageBinding) {
            super(layoutChatMessageBinding.getRoot());
            this.layoutChatMessageBinding = layoutChatMessageBinding;
        }
    }

    public List<IceLinkMessage> getDataSet() {
        return dataSet;
    }

    public void setDataSet(List<IceLinkMessage> dataSet) {
        this.dataSet = dataSet;
    }
}
