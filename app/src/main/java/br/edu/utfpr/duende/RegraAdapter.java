package br.edu.utfpr.duende;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RegraAdapter extends RecyclerView.Adapter<RegraAdapter.ViewHolder> {

    public interface AcaoRegraListener {
        void onEditarClick(AppRegra regra);
        void onExcluirClick(AppRegra regra);
    }

    private Context context;
    private List<AppRegra> regras;
    private AcaoRegraListener listener;

    public RegraAdapter(Context context, List<AppRegra> regras, AcaoRegraListener listener) {
        this.context = context;
        this.regras = regras;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_regra, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppRegra regra = regras.get(position);
        int usado = UsageStatsHelper.getMinutosUsadosHoje(context, regra.getPackageName());
        int limite = Math.max(regra.getLimiteMinutos(), 1);

        holder.txtAppName.setText(regra.getAppName());
        holder.txtPersonagem.setText("Personagem: " + regra.getPersonagem());
        holder.txtTempo.setText(usado + " de " + limite + " min usados hoje");
        holder.imgAvatar.setImageResource(R.drawable.ic_duende_placeholder);

        int porcentagem = Math.min((usado * 100) / limite, 100);
        holder.progressBar.setProgress(porcentagem);

        if (porcentagem >= 100) {
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#C62828")));
        } else if (porcentagem >= 75) {
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#EF6C00")));
        } else {
            holder.progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
        }

        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(regra));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluirClick(regra));
    }

    @Override
    public int getItemCount() {
        return regras.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView txtAppName, txtPersonagem, txtTempo;
        ProgressBar progressBar;
        ImageButton btnEditar, btnExcluir;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgItemAvatar);
            txtAppName = itemView.findViewById(R.id.txtItemAppName);
            txtPersonagem = itemView.findViewById(R.id.txtItemPersonagem);
            txtTempo = itemView.findViewById(R.id.txtItemTempo);
            progressBar = itemView.findViewById(R.id.progressItemUso);
            btnEditar = itemView.findViewById(R.id.btnItemEditar);
            btnExcluir = itemView.findViewById(R.id.btnItemExcluir);
        }
    }
}
