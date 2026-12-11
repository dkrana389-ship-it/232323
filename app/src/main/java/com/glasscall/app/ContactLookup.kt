package com.glasscall.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract

object ContactLookup {
    data class Info(val name: String?, val photo: Bitmap?)

    fun find(ctx: Context, number: String): Info? {
        if (number.isBlank()) return null
        if (ctx.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return null
        }
        return runCatching {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(number)
            )
            val projection = arrayOf(
                ContactsContract.PhoneLookup.DISPLAY_NAME,
                ContactsContract.PhoneLookup.PHOTO_URI
            )
            ctx.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val name = c.getString(0)
                    val photoUri = c.getString(1)
                    val bmp = photoUri?.let {
                        runCatching {
                            ctx.contentResolver.openInputStream(Uri.parse(it))?.use { s ->
                                BitmapFactory.decodeStream(s)
                            }
                        }.getOrNull()
                    }
                    Info(name, bmp)
                } else {
                    null
                }
            }
        }.getOrNull()
    }
}
