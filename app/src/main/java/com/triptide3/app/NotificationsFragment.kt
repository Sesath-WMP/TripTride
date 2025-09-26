// app/src/main/java/com/triptide3/app/NotificationsFragment.kt
package com.triptide3.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class NotificationsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate your XML: res/layout/notifications.xml
        return inflater.inflate(R.layout.notifications, container, false)
    }
}
