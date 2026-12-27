package com.techypie.todotaskapp

import java.io.Serializable

data class TASK(
    var id : String = "",
    var title : String = "",
    var description : String = "",
    var category : String = "",
    var priority : String = "",
    var status: String = "",
    var date : String = "",
) : Serializable
