package com.omgitsthecow.ledirremote

import android.content.Context
import org.json.JSONArray

data class DbLedProfile(
    val label: String,
    val address: Int,
    val addressHigh: Int,
    val commands: Map<Int, Int>
)

object LedDatabase {
    fun load(context: Context): List<DbLedProfile> {
        return try {
            val raw = context.assets.open("flipper_ir.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<DbLedProfile>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val cmdObj = obj.getJSONObject("c")
                val cmds = HashMap<Int, Int>()
                val keys = cmdObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    cmds[k.toInt()] = cmdObj.getInt(k)
                }
                list.add(
                    DbLedProfile(
                        label = obj.getString("l"),
                        address = obj.getInt("a"),
                        addressHigh = obj.getInt("h"),
                        commands = cmds
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
