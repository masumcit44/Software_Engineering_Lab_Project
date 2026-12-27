package com.eu.agroleaf

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.eu.agroleaf.data.Disease
import com.eu.agroleaf.data.DiseaseRepository

// Disease information list (F12, activity diagram 3.3). Tap a disease -> DiseaseDetailActivity.
class DiseaseListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_list)

        val diseases = DiseaseRepository(this).getAll()
        val list = findViewById<ListView>(R.id.lvDiseases)
        list.adapter = object : ArrayAdapter<Disease>(this, R.layout.item_disease, diseases) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: layoutInflater.inflate(R.layout.item_disease, parent, false)
                val disease = getItem(position)!!
                view.findViewById<TextView>(R.id.tvNameBn).text = disease.nameBn
                view.findViewById<TextView>(R.id.tvNameEn).text = disease.nameEn
                return view
            }
        }
        list.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DiseaseDetailActivity::class.java)
            intent.putExtra(DiseaseDetailActivity.EXTRA_DISEASE_ID, diseases[position].id)
            startActivity(intent)
        }
    }
}
