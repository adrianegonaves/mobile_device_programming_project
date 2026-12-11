// MyAdapterForConsulta.java
package pdm.projeto.vivabemapp;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

public class MyAdapterForConsulta extends ArrayAdapter<Consulta> {
    Context mContext;
    int mLayout;
    ArrayList<Consulta> mConsultas;
    DBConsultas mDB;
    VivaBemUtil mUtil;

    public MyAdapterForConsulta(
            @NonNull Context context,
            int resource,
            @NonNull ArrayList<Consulta> objects,
            DBConsultas pDB
    ) {
        super(context, resource, objects);
        this.mContext = context;
        this.mLayout = resource;
        this.mConsultas = objects;
        this.mDB = pDB;
        this.mUtil = new VivaBemUtil((Activity) context);
    }//construtor de MyAdapterForConsulta

    /*
    uma linha da lista de consultas
     */
    @NonNull
    @Override
    public View getView(
            int position,
            @Nullable View convertView,
            @NonNull ViewGroup parent
    ) {
        if (convertView == null) {
            LayoutInflater linf = LayoutInflater.from(mContext);
            convertView = linf.inflate(
                    mLayout,
                    parent,
                    false
            );
        }

        TextView tvSpecialty = convertView.findViewById(R.id.idTvAppointmentSpecialty);
        TextView tvDoctor = convertView.findViewById(R.id.idTvAppointmentDoctor);
        TextView tvWhen = convertView.findViewById(R.id.idTvAppointmentWhen);
        TextView tvPlace = convertView.findViewById(R.id.idTvAppointmentPlace);
        ImageButton ibDelete = convertView.findViewById(R.id.idIbDeleteAppointment);

        Consulta c = mConsultas.get(position);
        tvSpecialty.setText(c.mSpecialty);
        tvDoctor.setText(c.mDoctor);
        tvWhen.setText(c.mWhen);
        tvPlace.setText(c.mPlace);

        ibDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View pView) {
                boolean bDelete = pView.getId() == R.id.idIbDeleteAppointment;
                if (bDelete) actionDelete(c);
            }
        });

        return convertView;
    }//getView

    void actionDelete(Consulta pC) {
        mDB.deleteConsulta(pC.mId);
        mUtil.fb(mContext.getString(R.string.str_msg_appointment_deleted));
        ((MyAppointmentActivity) mContext).showAppointments();
    }//actionDelete
}//class MyAdapterForConsulta
