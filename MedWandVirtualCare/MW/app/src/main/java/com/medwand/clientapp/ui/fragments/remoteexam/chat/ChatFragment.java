package com.medwand.clientapp.ui.fragments.remoteexam.chat;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.ui.fragments.remoteexam.adapters.ChatRecyclerViewAdapter;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.ChatFragmentBinding;
import com.medwand.clientapp.liveswitch.LiveSwitch;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 6/26/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ChatFragment extends BasicFragment implements View.OnClickListener, Observer<List<IceLinkMessage>>, View.OnKeyListener, LiveSwitch.OnReceivedTextListener {

    private ChatFragmentBinding binding;
    private ChatRecyclerViewAdapter chatRecyclerViewAdapter;
    private RecyclerView.LayoutManager layoutManager;

    private RemoteExamViewModel remoteExamViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = ChatFragmentBinding.inflate(inflater, container, false);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        binding.recyclerView.setHasFixedSize(true);

//        layoutManager = new LinearLayoutManager(getContext());
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        binding.recyclerView.setLayoutManager(layoutManager);

        if(remoteExamViewModel != null)
            remoteExamViewModel.getLiveDataMessage().observe(getViewLifecycleOwner(), this);

        List<IceLinkMessage> listMessages = new LinkedList<>();

        chatRecyclerViewAdapter = new ChatRecyclerViewAdapter(listMessages);
        binding.recyclerView.setAdapter(chatRecyclerViewAdapter);

        binding.editTextMessage.setOnKeyListener(this);

        binding.buttonSendMessage.setOnClickListener(this);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onClick(View view) {
        if(view.getId() == R.id.buttonSendMessage){
            sendMessage();
        }
    }

    public void sendMessage(){
        String message = binding.editTextMessage.getText().toString();
        String cleanMessage = UtilityManager.cleanMessage(binding.editTextMessage.getText().toString());
        if (!message.equals(cleanMessage)) message = "Invalid message...";
        if(message != null && !message.trim().isEmpty()){
            remoteExamViewModel.onChatMessageReceived(new IceLinkMessage(getString(R.string.text_me), message));
            remoteExamViewModel.getLiveSwitch().sendChatMessage(message);
            binding.editTextMessage.setText("");

            new Handler().postDelayed(()->{
                onChanged(remoteExamViewModel.getLiveDataMessage().getValue());
            }, 100);
        }

        hideKeyboard();
    }

    public void hideKeyboard(){
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = binding.editTextMessage;
        if(view != null)
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

        UtilityManager.hideKeyboard(getActivity());
    }

    @Override
    public void onChanged(List<IceLinkMessage> iceLinkMessages) {
        getActivity().runOnUiThread(()->{
            int lastPost = chatRecyclerViewAdapter.getItemCount() - 1;
            chatRecyclerViewAdapter.setDataSet(iceLinkMessages);
//            chatRecyclerViewAdapter.notifyDataSetChanged();
            chatRecyclerViewAdapter.notifyItemRangeChanged(lastPost, iceLinkMessages.size());
            binding.recyclerView.scrollToPosition(chatRecyclerViewAdapter.getItemCount() - 1);
        });
    }

    public void setRemoteExamViewModel(RemoteExamViewModel remoteExamViewModel) {
        this.remoteExamViewModel = remoteExamViewModel;
    }

    @Override
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        if(keyEvent.getAction() == KeyEvent.ACTION_DOWN){
            sendMessage();
        }
        return true;
    }

    @Override
    public void onReceivedText(String name, String message) {

    }

    @Override
    public void onPeerJoined(String name) {

    }

    @Override
    public void onPeerLeft(String name) {

    }

    @Override
    public void onClientRegistered() {

    }

    @Override
    public void onClientUnregistered() {

    }

    public void onKeyPressed(int keyCode) {
        if(keyCode == KeyEvent.KEYCODE_ENTER){
            sendMessage();
        }
    }
}
