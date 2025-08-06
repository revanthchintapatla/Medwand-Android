package com.medwand.clientapp.ui.fragments.pcc;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;

import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.FragmentSelectPatientBinding;
import com.medwand.clientapp.databinding.LayoutPatientListItemBinding;
import com.medwand.clientapp.model.pcc.PccPatientResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Yadrian Serrano Garcia on 11/11/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ListViewPatientAdapter extends BaseAdapter implements Filterable {
    private Activity context;
    private List<PccPatientResponse> pccPatientList;
    private List<PccPatientResponse> filteredList;
    private MedWandViewModel medWandViewModel;

    public ListViewPatientAdapter(Activity context, List<PccPatientResponse> pccPatientResponses, MedWandViewModel medWandViewModel) {
        this.context = context;
        this.pccPatientList = pccPatientResponses;
        this.filteredList = pccPatientResponses;
        this.medWandViewModel = medWandViewModel;
    }

    @Override
    public int getCount() {
        if(filteredList == null) return 0;

        return filteredList.size();
    }

    @Override
    public Object getItem(int i) {
        return filteredList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup container) {
        LayoutPatientListItemBinding binding = LayoutPatientListItemBinding.inflate(context.getLayoutInflater(), container, false);

        binding.setPatientDetail(filteredList.get(position));

        binding.buttonExamine.setOnClickListener((v)->{
            medWandViewModel.getPccSelectedPatient().postValue(filteredList.get(position));
            medWandViewModel.getPccSelectedPatient().setValue(filteredList.get(position));
            medWandViewModel.requestCreatePCCAppointment();
//            Navigation.findNavController(binding.getRoot()).navigate(SelectPatientFragmentDirections.actionSelectPatientFragmentToSelfExamFragment(true, new ExamRoomPatientEntryResponse()));
        });

        return binding.getRoot();
    }

    @Override
    public Filter getFilter() {
        Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                FilterResults filterResults = new FilterResults();
                ArrayList<PccPatientResponse> filteredPatients = new ArrayList<>();

                charSequence = charSequence.toString().toLowerCase(Locale.ROOT);
                for ( PccPatientResponse patient: pccPatientList ) {
                    String fullName = patient.getFullName();
                    if(fullName.toLowerCase(Locale.ROOT).contains(charSequence.toString()) || patient.bedId.contains(charSequence.toString()) || patient.floorId.contains(charSequence.toString())){
                        filteredPatients.add(patient);
                    }
                }

//                filteredPatients.sort(new Comparator<PccPatientResponse>() {
//                    @Override
//                    public int compare(PccPatientResponse pccPatientResponse, PccPatientResponse t1) {
//                        return pccPatientResponse.firstName.compareToIgnoreCase(t1.firstName);
//                    }
//                });

                filterResults.count = filteredPatients.size();
                filterResults.values = filteredPatients;

                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                filteredList = (List<PccPatientResponse>) filterResults.values;
                notifyDataSetChanged();
            }
        };
        return filter;
    }
}
