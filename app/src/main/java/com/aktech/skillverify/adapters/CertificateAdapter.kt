package com.aktech.skillverify.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aktech.skillverify.R
import com.aktech.skillverify.models.CertificateModel
import java.text.SimpleDateFormat
import java.util.*

class CertificateAdapter(
    private val list: List<CertificateModel>,
    private val onClick: (CertificateModel) -> Unit
) : RecyclerView.Adapter<CertificateAdapter.CertVH>() {

    inner class CertVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val courseTv: TextView = itemView.findViewById(R.id.courseTv)
        val percentageTv: TextView = itemView.findViewById(R.id.percentageTv)
        val dateTv: TextView = itemView.findViewById(R.id.dateTv)

        fun bind(cert: CertificateModel) {

            courseTv.text = cert.name
            percentageTv.text = "Score: ${cert.percentage}%"

            val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(Date(cert.issuedAt))
            dateTv.text = "Issued on: $date"

            itemView.setOnClickListener {
                onClick(cert)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CertVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_certificate, parent, false)
        return CertVH(view)
    }

    override fun onBindViewHolder(holder: CertVH, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount() = list.size
}
