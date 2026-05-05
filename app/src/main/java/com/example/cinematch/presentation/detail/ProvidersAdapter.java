package com.example.cinematch.presentation.detail;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinematch.R;
import com.example.cinematch.model.Provider;

import java.util.List;

public class ProvidersAdapter extends RecyclerView.Adapter<ProvidersAdapter.ProviderViewHolder> {

    private final List<Provider> providers;

    public ProvidersAdapter(List<Provider> providers) {
        this.providers = (providers != null) ? providers : List.of();
    }

    @NonNull
    @Override
    public ProviderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_provider, parent, false);
        return new ProviderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProviderViewHolder holder, int position) {
        Provider provider = providers.get(position);
        holder.bind(provider);
    }

    @Override
    public int getItemCount() {
        return providers.size();
    }

    public static class ProviderViewHolder extends RecyclerView.ViewHolder {
        final ImageView logo;
        final TextView name;

        public ProviderViewHolder(@NonNull View itemView) {
            super(itemView);
            logo = itemView.findViewById(R.id.ivProvider);
            name = itemView.findViewById(R.id.tvProviderName);
        }

        public void bind(Provider provider) {
            name.setText(provider.getProviderName());

            String logoUrl = provider.getLogoPath();
            if (logoUrl != null && !logoUrl.isEmpty()) {
                Glide.with(itemView.getContext())
                        .load("https://image.tmdb.org/t/p/w92" + logoUrl)
                        .placeholder(R.drawable.placeholder_logo)
                        .error(R.drawable.error_logo)
                        .into(logo);
            } else {
                logo.setImageResource(R.drawable.placeholder_logo);
            }

            itemView.setOnClickListener(v -> {
                // TODO: Zastąp ten link prawdziwym reflinkiem z API
                String providerName = provider.getProviderName().toLowerCase();
                String url;
                if (providerName.contains("netflix")) {
                    url = "https://www.netflix.com";
                } else if (providerName.contains("hbo")) {
                    url = "https://www.hbomax.com";
                } else if (providerName.contains("disney")) {
                    url = "https://www.disneyplus.com";
                } else {
                    url = "https://www.google.com/search?q=" + provider.getProviderName();
                }

                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    itemView.getContext().startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(itemView.getContext(), "Nie można otworzyć linku", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}