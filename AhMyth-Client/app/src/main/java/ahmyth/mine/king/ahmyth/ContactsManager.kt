package ahmyth.mine.king.ahmyth

import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

object ContactsManager {

    fun getContacts(): JSONObject? {
        return try {
            LogUtils.d("ContactsManager", "getContacts", "Fetching contacts list")
            val contacts = JSONObject()
            val list = JSONArray()

            val context = MainService.getContextOfApplication() ?: return null
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            ) ?: return contacts.put("contactsList", list)

            try {
                while (cursor.moveToNext()) {
                    val contact = JSONObject()

                    val name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME))
                    val number = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))

                    contact.put("phoneNo", number)
                    contact.put("name", name)

                    list.put(contact)
                }
            } finally {
                cursor.close()
            }

            contacts.put("contactsList", list)
            LogUtils.i("ContactsManager", "getContacts", "Contacts fetched, ${list.length()} entries")
            contacts
        } catch (e: Exception) {
            LogUtils.e("ContactsManager", "getContacts", "Error getting contacts", e)
            null
        }
    }
}