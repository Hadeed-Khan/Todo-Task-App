package com.techypie.todotaskapp

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(context : Context, taskList : MutableList<TASK>) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    var context : Context
    var taskList : MutableList<TASK>


    init {
        this.context = context
        this.taskList = taskList
    }

    //es funtion se apni adapter ke layout wali file ko es class( TaskaAdapter) k sath attach krenge
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
       return ViewHolder(LayoutInflater.from(context).inflate(R.layout.adapter_task, parent, false ))
    }

    override fun getItemCount(): Int {
        return taskList.size
    }

    override fun onBindViewHolder(binding : ViewHolder, position: Int) {


        binding.srNoTV.text = "#${position+1}"
        binding.titleTV.text = taskList[position].title
        binding.dateTV.text = taskList[position].date

        var priority = taskList[position].priority.uppercase()
        var category = taskList[position].category
        var status = taskList[position].status

        setCategoryAndPriority_Status(priority, binding, category,status)

        binding.itemView.setOnClickListener {
            context.startActivity(Intent(context, ViewTaskActivity::class.java)
                .putExtra("task", taskList[position]))
        }


    }


    fun setCategoryAndPriority_Status(priority : String, binding: ViewHolder, category: String,status : String)
    {
        when(priority){
            "HIGH" ->{
                binding.priorityIndicator.setImageResource(R.drawable.high_indicator)
                binding.titleTV.setTextColor(context.resources.getColor(R.color.high, null))
            }
            "MEDIUM" ->{
                binding.priorityIndicator.setImageResource(R.drawable.medium_indicator)
                binding.titleTV.setTextColor(context.resources.getColor(R.color.medium, null))
            }
            else -> {
                binding.priorityIndicator.setImageResource(R.drawable.low_indicator)
                binding.titleTV.setTextColor(context.resources.getColor(R.color.low, null))
            }
        }
        when(category)
        {
            "Educational"->{
                binding.categoryImage.setImageResource(R.drawable.graduation_cap_icon)
            }
            "Luxury"->{
                binding.categoryImage.setImageResource(R.drawable.dollar_coin_solid_icon)
            }
            "Home"->{
                binding.categoryImage.setImageResource(R.drawable.home_icon)
            }
            else->{
                binding.categoryImage.setImageResource(R.drawable.cart_black_icon)
            }
        }
        when(status)
        {
            "COMPLETED" -> binding.statusImage.setImageResource(R.drawable.ic_tick)
            "PENDING"-> binding.statusImage.setImageResource(R.drawable.ic_cross_img)
        }
    }

    class ViewHolder(itemlayout : View) : RecyclerView.ViewHolder(itemlayout)
    {
        var titleTV = itemlayout.findViewById<TextView>(R.id.titleTV)
        var dateTV = itemlayout.findViewById<TextView>(R.id.dateTV)
        var srNoTV = itemlayout.findViewById<TextView>(R.id.srNoTV)
        var priorityIndicator = itemlayout.findViewById<ImageView>(R.id.priorityIndicator)
        var categoryImage = itemlayout.findViewById<ImageView>(R.id.categoryImageIV)
        var statusImage = itemlayout.findViewById<ImageView>(R.id.statusImg)
    }

}