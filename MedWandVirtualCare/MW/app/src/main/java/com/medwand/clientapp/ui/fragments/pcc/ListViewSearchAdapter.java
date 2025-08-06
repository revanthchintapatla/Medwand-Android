package com.medwand.clientapp.ui.fragments.pcc;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.navigation.Navigation;

import com.medwand.clientapp.R;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.LayoutSearchListItemBinding;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Yadrian Serrano Garcia on 11/11/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ListViewSearchAdapter extends BaseAdapter implements Filterable {
    private Activity context;
    private List<PccFacilityResponse> pccFacilityResponseList;
    private List<PccFacilityResponse> pccFacilityResponseListFull;
    private MedWandViewModel medWandViewModel;

    public ListViewSearchAdapter(Activity context, List<PccFacilityResponse> pccFacilityResponseList, MedWandViewModel medWandViewModel) {
        this.context = context;
        this.pccFacilityResponseListFull = pccFacilityResponseList;
        this.pccFacilityResponseList = pccFacilityResponseList;
        this.medWandViewModel = medWandViewModel;
    }

    @Override
    public int getCount() {
        return pccFacilityResponseList.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup container) {
        LayoutSearchListItemBinding binding = LayoutSearchListItemBinding.inflate(context.getLayoutInflater(), container, false);

        if (convertView == null) {
            convertView = context.getLayoutInflater().inflate(R.layout.layout_search_list_item, container, false);
        }

        binding.setFacilityName(pccFacilityResponseList.get(position).facilityName);
        binding.setFacilityAddress(pccFacilityResponseList.get(position).addressLine1);

        binding.buttonSelect.setOnClickListener((v)->{
            medWandViewModel.requestPCCPatients(pccFacilityResponseList.get(position).facId);
            // Cache the selected facility ID for if we need to recover
            UtilityManager.setPccFacilityIdCache(pccFacilityResponseList.get(position).facId);
            Navigation.findNavController(binding.getRoot()).navigate(SearchFacilityFragmentDirections.actionSearchFacilityFragmentToSelectPatientFragment2());
        });

        return binding.getRoot();
    }

    @Override
    public Filter getFilter() {
        Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                FilterResults filterResults = new FilterResults();
                ArrayList<PccFacilityResponse> filteredFacilities = new ArrayList<>();

                charSequence = charSequence.toString().toLowerCase(Locale.ROOT);
                for ( PccFacilityResponse facility: pccFacilityResponseListFull ) {
                    if(facility.facId.contains(charSequence.toString()) || facility.facilityName.toLowerCase(Locale.ROOT).contains(charSequence.toString()) ||
                       facility.addressLine1.toLowerCase(Locale.ROOT).contains(charSequence.toString()) ){
                        filteredFacilities.add(facility);
                    }
                }

                filterResults.count = filteredFacilities.size();
                filterResults.values = filteredFacilities;

                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                pccFacilityResponseList = (List<PccFacilityResponse>) filterResults.values;
                notifyDataSetChanged();
            }
        };
        return filter;
    }
}
