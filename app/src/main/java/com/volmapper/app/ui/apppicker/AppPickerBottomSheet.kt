package com.volmapper.app.ui.apppicker

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.setFragmentResult
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.volmapper.app.databinding.BottomSheetAppPickerBinding
import com.volmapper.app.models.AppInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppPickerBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAppPickerBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: AppPickerAdapter

    companion object {
        const val RESULT_KEY = "app_picker_result"
        const val EXTRA_PACKAGE = "package_name"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetAppPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AppPickerAdapter(emptyList()) { app ->
            setFragmentResult(RESULT_KEY, bundleOf(EXTRA_PACKAGE to app.packageName))
            dismiss()
        }

        binding.rvApps.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@AppPickerBottomSheet.adapter
        }

        binding.etAppSearch.doAfterTextChanged { text ->
            adapter.filter(text?.toString() ?: "")
        }

        binding.progressApps.visibility = View.VISIBLE
        loadApps()
    }

    private fun loadApps() {
        CoroutineScope(Dispatchers.IO).launch {
            val pm = requireContext().packageManager
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos: List<ResolveInfo> = pm.queryIntentActivities(launchIntent, 0)
            val apps = resolveInfos
                .map { ri ->
                    AppInfo(
                        packageName = ri.activityInfo.packageName,
                        appName = ri.loadLabel(pm).toString(),
                        icon = ri.loadIcon(pm)
                    )
                }
                .sorted()

            withContext(Dispatchers.Main) {
                if (_binding == null) return@withContext
                adapter = AppPickerAdapter(apps) { app ->
                    setFragmentResult(RESULT_KEY, bundleOf(EXTRA_PACKAGE to app.packageName))
                    dismiss()
                }
                binding.rvApps.adapter = adapter
                binding.progressApps.visibility = View.GONE

                // Re-apply current search query
                val query = binding.etAppSearch.text?.toString() ?: ""
                if (query.isNotBlank()) adapter.filter(query)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
