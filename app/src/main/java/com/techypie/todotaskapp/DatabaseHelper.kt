package com.techypie.todotaskapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlin.math.sin

class DatabaseHelper(context : Context) : SQLiteOpenHelper(context,"TODO_TASK", null, 1) {

    init {
            writableDatabase.execSQL("CREATE TABLE IF NOT EXISTS TASKS(ID INTEGER PRIMARY KEY AUTOINCREMENT, TITLE TEXT, DESCRIPTION TEXT, CATEGORY TEXT, PRIORITY TEXT, STATUS TEXT, DATE TEXT)")
    }


    fun insertTask(title : String, des : String, cat : String, prior : String, status : String, date : String)  : String
    {
        var content = ContentValues()
        content.put("TITLE", title)
        content.put("DESCRIPTION", des)
        content.put("CATEGORY", cat)
        content.put("PRIORITY", prior)
        content.put("STATUS", status)
        content.put("DATE", date)
        var result = writableDatabase.insert("TASKS", null, content)

        if(result == -1L){
            return "Error"
        }else{
            return "Success"
        }
    }

    fun getAllTasks() : MutableList<TASK>
    {
        var cursor = writableDatabase.rawQuery("SELECT * FROM TASKS", null)
        var taskList = mutableListOf<TASK>()
        while (cursor.moveToNext())
        {
            var id = cursor.getString(0)
            var title = cursor.getString(1)
            var des = cursor.getString(2)
            var cat = cursor.getString(3)
            var prior = cursor.getString(4)
            var status = cursor.getString(5)
            var date = cursor.getString(6)

            var singleTask = TASK(id, title, des, cat, prior, status, date)
            taskList.add(singleTask)
        }
        return taskList

    }

    fun getSearchTask(itemToSearch : String) : String
    {
        var cursor = writableDatabase.rawQuery("SELECT TITLE FROM TASKS WHERE TITLE = $itemToSearch ", null)
       var title = ""
        while (cursor.moveToNext())
        {
            var id = cursor.getString(0)
            var title = cursor.getString(1)
        }
        return title

    }

    fun getTitleOnly() : MutableList<String>
    {
        var cursor = writableDatabase.rawQuery("SELECT TITLE FROM TASKS",null)
        var titleList = mutableListOf<String>()
        while (cursor.moveToNext())
        {
            var title = cursor.getString(0)
            titleList.add(title)
        }
        return titleList
    }

    fun getLastAddedTask() : TASK
    {
        var cursor = writableDatabase.rawQuery("SELECT * FROM TASKS", null)
        cursor.moveToPosition(cursor.count-1)

        var id = cursor.getString(0)
        var title = cursor.getString(1)
        var des = cursor.getString(2)
        var cat = cursor.getString(3)
        var prior = cursor.getString(4)
        var status = cursor.getString(5)
        var date = cursor.getString(6)

        var singleTask = TASK(id, title, des, cat, prior, status, date)
        return  singleTask
    }

    fun deleteTask(id : String) : String
    {
        var numberOfDeletedTasks = writableDatabase.delete("TASKS", "ID=?", arrayOf(id))
        if(numberOfDeletedTasks > 0)
        {
            return "DELETED"
        }else{
            return "NOT DELETED"
        }
    }

    // Update Task
    fun updateTask(id :String, title: String , des: String, cat: String, proi : String,status: String , date: String) : Boolean
    {
        var content = ContentValues()
        content.put("TITLE", title)
        content.put("DESCRIPTION", des)
        content.put("CATEGORY", cat)
        content.put("PRIORITY", proi)
        content.put("STATUS", status)
        content.put("DATE", date)
        var noofUpdates = writableDatabase.update("TASKS",content,"ID=?", arrayOf(id))
        return noofUpdates > 0
    }




    override fun onCreate(p0: SQLiteDatabase?) {

    }

    override fun onUpgrade(p0: SQLiteDatabase?, p1: Int, p2: Int) {

    }


}
