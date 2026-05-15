package com.example.embun.ui.timeline;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.embun.R;
import com.example.embun.ui.detail.EntryDetailActivity;
import com.example.embun.ui.search.SearchActivity;

public class TimelineFragment extends Fragment {

    private TimelineViewModel viewModel;
    private TimelineAdapter adapter;
    private RecyclerView rv;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timeline, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(TimelineViewModel.class);

        rv = view.findViewById(R.id.rv_entries);
        emptyState = view.findViewById(R.id.empty_state);

        adapter = new TimelineAdapter(item ->
                startActivity(EntryDetailActivity.intent(requireContext(), item.entry.id))
        );
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        ImageButton btnSearch = view.findViewById(R.id.btn_search);
        btnSearch.setOnClickListener(v ->
                startActivity(new android.content.Intent(requireContext(), SearchActivity.class)));

        viewModel.getEntries().observe(getViewLifecycleOwner(), list -> {
            boolean empty = list == null || list.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            adapter.submitList(list);
        });
    }
}
