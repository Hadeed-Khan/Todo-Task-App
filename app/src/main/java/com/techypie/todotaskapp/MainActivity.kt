package com.techypie.todotaskapp

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.techypie.todotaskapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    lateinit var databaseHelper: DatabaseHelper
    lateinit var taskList: MutableList<TASK>
    lateinit var taskAdapter: TaskAdapter
    lateinit var filterTaskList: MutableList<TASK>
    lateinit var searchTaskList: MutableList<TASK>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


    }

    fun initializeEverything() {
        filterTaskList = ArrayList()
        searchTaskList = ArrayList()
        databaseHelper = DatabaseHelper(this@MainActivity)

        //getting and setting data
        taskList = databaseHelper.getAllTasks()
        taskAdapter = TaskAdapter(this@MainActivity, taskList)
        binding.recyclerView.adapter = taskAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)


        // filters...
        var categoryFilterList = resources.getStringArray(R.array.category).toMutableList()
        var priorityFilterList = resources.getStringArray(R.array.priority).toMutableList()

        categoryFilterList.add(0, "ALL")
        priorityFilterList.add(0, "ALL")

        var arrayAdapterC = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, categoryFilterList)
        var arrayAdapterp = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, priorityFilterList)
        arrayAdapterp.setDropDownViewResource(R.layout.spinner_bg)
        arrayAdapterC.setDropDownViewResource(R.layout.spinner_bg)

        binding.categorySP.adapter = arrayAdapterC
        binding.prioritySP.adapter = arrayAdapterp

        // sorting...
        var categoryList = resources.getStringArray(R.array.category).toMutableList()
        var priorityList = resources.getStringArray(R.array.priority).toMutableList()
        var statusList  = resources.getStringArray(R.array.status).toMutableList()

        var allList = mutableListOf<String>()
        allList.addAll(statusList)
        allList.addAll(categoryList)
        allList.addAll(priorityList)


        var sortSpinnerAdapter = ArrayAdapter(this@MainActivity,android.R.layout.simple_list_item_1,allList)
        binding.statusSort.adapter = sortSpinnerAdapter

        binding.newTask.setOnClickListener {
            showNewTaskDialog()
        }

        binding.switchView.setOnClickListener {

            if (binding.recyclerView.layoutManager is GridLayoutManager) {
                binding.recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
                binding.switchView.setImageResource(R.drawable.ic_grid)
            } else {
                binding.recyclerView.layoutManager = GridLayoutManager(this@MainActivity, 2)
                binding.switchView.setImageResource(R.drawable.ic_list)
            }
        }

        // for Visible Filter Box
        binding.filterButtonIV.setOnClickListener {
            if (binding.filterBox.visibility == View.GONE) {
                var animation = AnimationUtils.loadAnimation(this@MainActivity, R.anim.show_toolbar)
                binding.filterBox.startAnimation(animation)
                binding.filterBox.visibility = View.VISIBLE

            }
            else{
                var animation = AnimationUtils.loadAnimation(this@MainActivity, R.anim.hide_toolbar)
                binding.filterBox.startAnimation(animation)

                animation.setAnimationListener(object : AnimationListener {
                    override fun onAnimationStart(p0: Animation?) {

                    }

                    override fun onAnimationEnd(p0: Animation?) {
                       binding.filterBox.visibility = View.GONE
                    }

                    override fun onAnimationRepeat(p0: Animation?) {

                    }

                })
            }


        }


        // for Clear filter
        binding.clearFilterButton.setOnClickListener {
            binding.recyclerView.adapter = null
            taskAdapter = TaskAdapter(this@MainActivity,taskList)
            binding.recyclerView.adapter = taskAdapter
            binding.categorySP.setSelection(0)
            binding.prioritySP.setSelection(0)
            binding.statusSP.setSelection(0)
        }

        // for filter
        binding.applyfilterBT.setOnClickListener {
            filterData()
        }

        // for Date
        binding.dateButton.setOnClickListener {
            showDateDialog()
        }

        // for Search
        binding.searchET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                searchTaskList.clear()
                var itemToSearch = binding.searchET.text.toString()
                if (itemToSearch.isEmpty()) {

                    binding.recyclerView.adapter = null
                    taskAdapter = TaskAdapter(this@MainActivity, taskList)
                    binding.recyclerView.adapter = taskAdapter

                }

                if (itemToSearch.length < 3)
                    return

                for (task in taskList) {
                    if (task.title.contains(itemToSearch, true) || task.description.contains(itemToSearch, true)) {
                        searchTaskList.add(task)
                    }

                }

                binding.recyclerView.adapter = null
                taskAdapter = TaskAdapter(this@MainActivity, searchTaskList)
                binding.recyclerView.adapter = taskAdapter


            }

            override fun afterTextChanged(p0: Editable?) {

            }

        })


        binding.accendingSpinner.onItemSelectedListener = object : OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                val selectedSorting = binding.accendingSpinner.selectedItem.toString()

                if(selectedSorting == "DEFAULT")
                {
                    binding.recyclerView.adapter = null
                    taskAdapter = TaskAdapter(this@MainActivity, taskList)
                    binding.recyclerView.adapter = taskAdapter
                    return
                }

                if(selectedSorting == "ACCENDING")
                {
                    //lambda function (inline function -> it uses iterator (loop)
                    var sortedList = taskList.sortedBy {
                        it.title.lowercase()
                    }
                    binding.recyclerView.adapter = null
                    taskAdapter = TaskAdapter(this@MainActivity, sortedList.toMutableList())
                    binding.recyclerView.adapter = taskAdapter
                }else{
                    //lambda function (inline function -> it uses iterator (loop)
                    var sortedListforAccending = taskList.sortedByDescending {
                        it.title.lowercase()
                    }
                    binding.recyclerView.adapter = null
                    taskAdapter = TaskAdapter(this@MainActivity, sortedListforAccending.toMutableList())
                    binding.recyclerView.adapter = taskAdapter
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

        }


        binding.statusSort.onItemSelectedListener = object : OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                var selectedSort = binding.statusSort.selectedItem.toString()


                if(selectedSort == "ALL")
                {
                    binding.recyclerView.adapter = null
                    taskAdapter = TaskAdapter(this@MainActivity, taskList)
                    binding.recyclerView.adapter = taskAdapter
                    return
                }
                var sortedList = listOf<TASK>()

                when(selectedSort)
                {
                    in categoryList -> sortedList = taskList.sortedBy {
                        it.category != selectedSort
                    }
                    in statusList -> sortedList = taskList.sortedBy {
                        it.status != selectedSort
                    }
                    in priorityList -> sortedList = taskList.sortedBy {
                        it.priority != selectedSort
                    }
                }

                binding.recyclerView.adapter = null
                taskAdapter = TaskAdapter(this@MainActivity, sortedList.toMutableList())
                binding.recyclerView.adapter = taskAdapter

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

        }


    }


    fun filterData()
    {

        if (binding.categorySP.selectedItemPosition == 0 && binding.prioritySP.selectedItemPosition == 0 && binding.statusSP.selectedItemPosition == 0)
        {
            Toast.makeText(this@MainActivity, "Please add filter", Toast.LENGTH_SHORT).show()
            binding.recyclerView.adapter = null
            taskAdapter = TaskAdapter(this@MainActivity, taskList)
            binding.recyclerView.adapter = taskAdapter
            return
        }
        binding.recyclerView.adapter = null
        filterTaskList.clear()

        var category = binding.categorySP.selectedItem.toString()
        var priority = binding.prioritySP.selectedItem.toString()
        var status = binding.statusSP.selectedItem.toString()

        for(task in taskList)
        {
            if (task.category == category && task.priority == priority && task.status == status)
            {
                filterTaskList.add(task)

            }

           else if (task.category == category && task.priority == priority && binding.statusSP.selectedItemPosition == 0){
                filterTaskList.add(task)
           }

            else if (task.priority == priority && task.status == status && binding.categorySP.selectedItemPosition == 0){
                filterTaskList.add(task)
            }

            else if (task.status == status && task.category == category && binding.prioritySP.selectedItemPosition == 0){
                filterTaskList.add(task)
            }
                //for Single Filter
            else if (task.category == category && binding.prioritySP.selectedItemPosition == 0 && binding.statusSP.selectedItemPosition == 0){
                filterTaskList.add(task)
            }
            else if (task.priority == priority && binding.categorySP.selectedItemPosition == 0 && binding.statusSP.selectedItemPosition == 0){
                filterTaskList.add(task)
            }
            else if (task.status == status && binding.categorySP.selectedItemPosition == 0 && binding.prioritySP.selectedItemPosition == 0){
                filterTaskList.add(task)
            }

        }

        binding.recyclerView.adapter = null
        taskAdapter = TaskAdapter(this@MainActivity,filterTaskList)
        binding.recyclerView.adapter = taskAdapter


    }

    fun showDateDialog() {
        var builder = AlertDialog.Builder(this@MainActivity)
        var layout = layoutInflater.inflate(R.layout.date_dialog, null)
        builder.setView(layout)
        var alertDialog = builder.create()

        alertDialog.show()
        alertDialog.setCancelable(false)

        var date = layout.findViewById<DatePicker>(R.id.dateDP)
        var applyButton = layout.findViewById<Button>(R.id.applyButton)
        var cancelButton = layout.findViewById<Button>(R.id.cancelBT)

        cancelButton.setOnClickListener {
            alertDialog.dismiss()
        }

        applyButton.setOnClickListener {
            var day = date.dayOfMonth
            var month = date.month + 1
            var year = date.year

            var date = "$day/$month/$year"

            filterTaskList.clear()

            for (singleTask in taskList) {
                if (singleTask.date == date) {
                    filterTaskList.add(singleTask)
                }
            }

            binding.recyclerView.adapter = null
            taskAdapter = TaskAdapter(this@MainActivity, filterTaskList)
            binding.recyclerView.adapter = taskAdapter

            alertDialog.dismiss()


        }


    }

    fun showNewTaskDialog() {

        var builder = AlertDialog.Builder(this@MainActivity)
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
                Toast.makeText(this@MainActivity, "Fill all data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            var insertionStatus = databaseHelper.insertTask(title, desc, cat, prior, status, date)
            Toast.makeText(this@MainActivity, "$insertionStatus", Toast.LENGTH_SHORT).show()
            alertDialog.dismiss()

            var singleTask = databaseHelper.getLastAddedTask()
            taskList.add(singleTask)
            taskAdapter.notifyItemInserted(taskList.size - 1)


        }


    }

    override fun onResume() {
        super.onResume()
        initializeEverything()
    }

}

