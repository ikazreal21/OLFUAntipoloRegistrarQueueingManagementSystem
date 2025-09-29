package com.example.olfuantipoloregistrarqueueingmanagementsystem

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.olfuantipoloregistrarqueueingmanagementsystem.api.QueueResponse
import com.example.olfuantipoloregistrarqueueingmanagementsystem.api.RequestItem
import com.example.olfuantipoloregistrarqueueingmanagementsystem.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class QueueFragment : Fragment() {

    private lateinit var requestsContainer: LinearLayout
    private lateinit var queueNumberText: TextView
    private lateinit var queueMessageText: TextView
    private lateinit var nowServingText: TextView
    private lateinit var lineText: TextView
    private lateinit var nameText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val refreshInterval: Long = 5000 // 5 seconds
    private val myStudentNumber = "03229425" // Make sure this matches API exactly

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_queue, container, false)

        requestsContainer = view.findViewById(R.id.requestsContainer)
        queueNumberText = view.findViewById(R.id.queueNumberText)
        queueMessageText = view.findViewById(R.id.queueMessageText)
        nowServingText = view.findViewById(R.id.nowServingText)
        lineText = view.findViewById(R.id.lineText)
        nameText = view.findViewById(R.id.nameText)

        startAutoRefresh()
        return view
    }

    private fun startAutoRefresh() {
        handler.post(object : Runnable {
            override fun run() {
                loadQueueAndRequests()
                handler.postDelayed(this, refreshInterval)
            }
        })
    }

    private fun loadQueueAndRequests() {
        RetrofitClient.instance.getQueueWithRequests(myStudentNumber)
            .enqueue(object : Callback<QueueResponse> {
                override fun onResponse(
                    call: Call<QueueResponse>,
                    response: Response<QueueResponse>
                ) {
                    if (!isAdded || context == null) return
                    if (!response.isSuccessful) return
                    val queueResponse = response.body() ?: return
                    if (!queueResponse.success) return

                    // Debug logging
                    Log.d("QueueFragment", "Full queue response: ${queueResponse.queue}")

                    queueResponse.queue?.forEach { it.isUserQueue = it.student_number.trim() == myStudentNumber.trim() }

                    // User's queue
                    val userQueue = queueResponse.queue?.firstOrNull { it.isUserQueue }

                    queueNumberText.text = userQueue?.queueing_num ?: "--"
                    queueMessageText.text = when (userQueue?.status) {
                        "Serving" -> "\uD83C\uDF89 It's your turn! Please proceed to the counter."
                        "Pending" -> "You are ${userQueue.serving_position ?: "--"} in line."
                        else -> "Your request is ${userQueue?.status ?: "--"}."
                    }

                    // Now Serving
                    val servingQueue = queueResponse.queue?.firstOrNull { it.status == "Serving" }
                    if (servingQueue != null) {
                        nowServingText.text = servingQueue.queueing_num ?: "--"
                        lineText.text = "Line: ${servingQueue.serving_position ?: "--"}"
                        nameText.text = "Name: ${servingQueue.first_name} ${servingQueue.last_name}"
                    } else {
                        nowServingText.text = "--"
                        lineText.text = "Line: --"
                        nameText.text = "Name: --"
                    }

                    // Debug each queue item
                    queueResponse.queue?.forEach {
                        Log.d("QueueFragment", "Queue: student=${it.student_number}, num=${it.queueing_num}, status=${it.status}, serving_pos=${it.serving_position}")
                    }

                    displayRequests(queueResponse.requests ?: emptyList())
                }

                override fun onFailure(call: Call<QueueResponse>, t: Throwable) {
                    if (!isAdded || context == null) return
                    Log.e("QueueFragment", "Queue API call failed: ${t.message}")
                }
            })
    }

    private fun displayRequests(requests: List<RequestItem>) {
        if (!isAdded || context == null) return

        requestsContainer.removeAllViews()
        val weightSum = 10f

        // HEADER
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#008C45"))
            setPadding(12, 12, 12, 12)
            this.weightSum = weightSum
        }

        fun createHeaderText(text: String, weight: Float) = TextView(context).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
            gravity = Gravity.CENTER
        }

        header.addView(createHeaderText("Date Requested", 3f))
        header.addView(createHeaderText("Documents", 3f))
        header.addView(createHeaderText("Status", 2f))
        header.addView(createHeaderText("Remarks / Action", 2f))
        requestsContainer.addView(header)

        if (requests.isEmpty()) {
            val emptyText = TextView(context).apply {
                text = "You have not submitted any requests yet."
                setPadding(16, 16, 16, 16)
                setTextColor(Color.DKGRAY)
                textSize = 14f
                gravity = Gravity.CENTER
            }
            requestsContainer.addView(emptyText)
            return
        }

        val sdfInput = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val sdfOutput = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault())

        // ROWS
        requests.forEach { req ->
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(12, 12, 12, 12)
                this.weightSum = weightSum
                setBackgroundColor(Color.parseColor("#F5F5F5"))
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 8)
                layoutParams = params
            }

            fun createCell(text: String?, weight: Float) = TextView(context).apply {
                this.text = text ?: ""
                setTextColor(Color.BLACK)
                textSize = 14f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
                gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL
            }

            val formattedDate = try {
                sdfInput.parse(req.created_at)?.let { sdfOutput.format(it) } ?: req.created_at
            } catch (e: Exception) {
                req.created_at
            }

            row.addView(createCell(formattedDate, 3f))
            row.addView(createCell(req.documents, 3f))
            row.addView(createCell(req.status, 2f))
            row.addView(createCell(req.remarks, 2f))

            requestsContainer.addView(row)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
    }
}
