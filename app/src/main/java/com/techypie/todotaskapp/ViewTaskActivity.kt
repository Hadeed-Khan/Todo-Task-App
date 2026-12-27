package com.techypie.todotaskapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.techypie.todotaskapp.databinding.ActivityViewTaskBinding

class ViewTaskActivity : AppCompatActivity() {


    lateinit var binding : ActivityViewTaskBinding
    lateinit var currentTask : TASK
    lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityViewTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeEverything()

    }

    fun initializeEverything()
    {
        databaseHelper = DatabaseHelper(this@ViewTaskActivity)
        currentTask = intent.getSerializableExtra("task") as TASK
        setData()

        binding.deleteBT.setOnClickListener {
            var status = databaseHelper.deleteTask(currentTask.id)
            Toast.makeText(this@ViewTaskActivity, status, Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.updateBT.setOnClickListener {
            showUpdateDialog()
        }

    }

    fun showUpdateDialog()
    {
        var builder = AlertDialog.Builder(this@ViewTaskActivity)
        var layout = layoutInflater.inflate(R.layout.dialog_new_task, null)

        builder.setView(layout)

        var alertDialog = builder.create()
        alertDialog.setCancelable(false)
        alertDialog.show()

        var titleET = layout.findViewById<EditText>(R.id.titleET)
        var descriptionET = layout.findViewById<EditText>(R.id.descriptionET)
        var categorySP = layout.findViewById<Spinner>(R.id.spinnerCategory)
        var prioriotySP = layout.findViewById<Spinner>(R.id.spinnerPriority)
        var statusCB = layout.findViewById<CheckBox>(R.id.statusCB)
        var datePicker = layout.findViewById<DatePicker>(R.id.datePicker)

        var dateBT = layout.findViewById<Button>(R.id.dateBT)
        var cancelBT = layout.findViewById<Button>(R.id.cancelBT)
        var addBT = layout.findViewById<Button>(R.id.addBT)


        //previous data
        addBT.text = "UPDATE"
        titleET.setText("${currentTask.title}")
        descriptionET.setText("${currentTask.description}")

        if(currentTask.status == "COMPLETED"){
            statusCB.isChecked = true
        }else{
            statusCB.isChecked = false
        }


        var categoryList = resources.getStringArray(R.array.category).toMutableList()
        var priorityList = resources.getStringArray(R.array.priority).toMutableList()


        var priviousCategory = currentTask.category
        var prioviusPriority = currentTask.priority

        var catIndex = categoryList.indexOf(priviousCategory)
        var priorityIndex = priorityList.indexOf(prioviusPriority)

        categorySP.setSelection(catIndex)
        prioriotySP.setSelection(priorityIndex)

        var previousDate = currentTask.date

        var parts = previousDate.split("/").toMutableList()
        var day = parts[0].toInt()
        var month = parts[1].toInt() - 1
        var year = parts[2].toInt()

        datePicker.updateDate(year, month, day)






        dateBT.setOnClickListener {
            if (datePicker.visibility == View.VISIBLE) {
                datePicker.visibility = View.GONE
            } else {
                datePicker.visibility = View.VISIBLE
            }
        }

        cancelBT.setOnClickListener {
            alertDialog.dismiss()
        }

        addBT.setOnClickListener {

            var title = titleET.text.toString()
            var desc = descriptionET.text.toString()
            var cat = categorySP.selectedItem.toString()
            var prior = prioriotySP.selectedItem.toString()
            var status = ""

            var d = datePicker.dayOfMonth
            var m = datePicker.month + 1
            var y = datePicker.year

            var date = "$d/$m/$y"

            if (statusCB.isChecked) {
                status = "COMPLETED"
            } else {
                status = "PENDING"
            }

            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this@ViewTaskActivity, "Fill all data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var updateTask = databaseHelper.updateTask(currentTask.id,title,desc,cat,prior,status,date)
            Toast.makeText(this@ViewTaskActivity, "$updateTask", Toast.LENGTH_SHORT).show()
            alertDialog.dismiss()
            finish()
        }
    }


    fun setData() {
        binding.titleTV.text = currentTask.title
        binding.desTV.text = currentTask.description
        binding.dateTV.text = currentTask.date
        binding.catTV.text = currentTask.category


        var priority = currentTask.priority.uppercase()
        var status = currentTask.status.uppercase()

        when(priority){
            "HIGH" ->{
                binding.priorityImg.setImageResource(R.drawable.high_indicator)
            }
            "MEDIUM" ->{
                binding.priorityImg.setImageResource(R.drawable.medium_indicator)
            }
            else -> {
                binding.priorityImg.setImageResource(R.drawable.low_indicator)
            }
        }

        when(status){
            "PENDING" -> binding.statusImg.setImageResource(R.drawable.ic_cross_img)
            "COMPLETED" -> binding.statusImg.setImageResource(R.drawable.ic_tick)
        }
    }
}