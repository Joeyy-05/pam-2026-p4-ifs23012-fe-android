package org.delcom.pam_p4_ifs23012.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        Home(path = "home"),
        Profile(path = "profile"),

        // Rute bawaan Delcom Plants
        Plants(path = "plants"),
        PlantsAdd(path = "plants/add"),
        PlantsDetail(path = "plants/{plantId}"),
        PlantsEdit(path = "plants/{plantId}/edit"),

        // TAMBAHKAN RUTE HEADSETS DI SINI
        Headsets(path = "headsets"),
        HeadsetsAdd(path = "headsets/add"),
        HeadsetsDetail(path = "headsets/{headsetId}"),
        HeadsetsEdit(path = "headsets/{headsetId}/edit")
    }
}