package br.edu.utfpr.duende;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoricoAdapter extends RecyclerView.Adapter<HistoricoAdapter.ViewHolder> {

    private Context context;
    private List<EventoIntervencao> lista;

    public HistoricoAdapter(Context context, List<EventoIntervencao> lista) {
        this.context = context;
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_historico, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventoIntervencao item = lista.get(position);
        holder.txtApp.setText(item.getAppName() + " • " + item.getMinutosUsados() + " min");
        holder.txtDetalhes.setText(item.getDataHora() + " (" + item.getPersonagem() + ")");
        holder.txtAcao.setText(item.getAcaoUsuario());

        if (item.getAcaoUsuario().contains("Encerrou")) {
            holder.txtAcao.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.txtAcao.setTextColor(Color.parseColor("#E65100"));
        }
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtApp, txtDetalhes, txtAcao;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtApp = itemView.findViewById(R.id.txtHistApp);
            txtDetalhes = itemView.findViewById(R.id.txtHistDetalhes);
            txtAcao = itemView.findViewById(R.id.txtHistAcao);
        }
    }
}
