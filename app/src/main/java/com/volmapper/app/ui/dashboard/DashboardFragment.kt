package com.volmapper.app.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.volmapper.app.R
import com.volmapper.app.accessibility.VolumeButtonAccessibilityService
import com.volmapper.app.actions.ActionType
import com.volmapper.app.databinding.FragmentDashboardBinding
import com.volmapper.app.databinding.ItemButtonRowBinding
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.models.ButtonKey
import com.volmapper.app.ui.actionpicker.ActionPickerBottomSheet
import com.volmapper.app.utils.PermissionHelper
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRowLabels()
        setupClickListeners()
        observeViewModel()
        listenForActionResult()
    }

    override fun onResume() {
        super.onResume()
        updateStatusCards()
    }

    // ── Static row label init ─────────────────────────────────────────────

    private fun initRowLabels() {
        binding.rowVolUpSingle.tvPressType.setText(R.string.press_single)
        binding.rowVolUpSingle.ivPressTypeIcon.setImageResource(R.drawable.ic_tap)
        binding.rowVolUpDouble.tvPressType.setText(R.string.press_double)
        binding.rowVolUpDouble.ivPressTypeIcon.setImageResource(R.drawable.ic_double_tap)
        binding.rowVolUpLong.tvPressType.setText(R.string.press_long)
        binding.rowVolUpLong.ivPressTypeIcon.setImageResource(R.drawable.ic_long_press)

        binding.rowVolDownSingle.tvPressType.setText(R.string.press_single)
        binding.rowVolDownSingle.ivPressTypeIcon.setImageResource(R.drawable.ic_tap)
        binding.rowVolDownDouble.tvPressType.setText(R.string.press_double)
        binding.rowVolDownDouble.ivPressTypeIcon.setImageResource(R.drawable.ic_double_tap)
        binding.rowVolDownLong.tvPressType.setText(R.string.press_long)
        binding.rowVolDownLong.ivPressTypeIcon.setImageResource(R.drawable.ic_long_press)
    }

    // ── Status cards ──────────────────────────────────────────────────────

    private fun updateStatusCards() {
        val ctx = requireContext()
        val accessEnabled = PermissionHelper.isAccessibilityServiceEnabled(ctx)
        val batteryIgnored = PermissionHelper.isBatteryOptimizationIgnored(ctx)
        val serviceRunning = VolumeButtonAccessibilityService.isRunning

        binding.ivAccessibilityStatus.setImageResource(
            if (accessEnabled) R.drawable.ic_check_circle else R.drawable.ic_error
        )
        binding.tvAccessibilityStatus.text = when {
            !accessEnabled -> getString(R.string.status_accessibility_disabled)
            serviceRunning -> getString(R.string.status_accessibility_running)
            else -> getString(R.string.status_accessibility_enabled)
        }
        binding.tvAccessibilityStatus.setTextColor(color(
            if (accessEnabled) R.color.status_ok else R.color.status_error
        ))
        binding.btnFixAccessibility.visibility = if (!accessEnabled) View.VISIBLE else View.GONE

        binding.ivBatteryStatus.setImageResource(
            if (batteryIgnored) R.drawable.ic_check_circle else R.drawable.ic_warning
        )
        binding.tvBatteryStatus.text =
            if (batteryIgnored) getString(R.string.status_battery_ignored)
            else getString(R.string.status_battery_optimized)
        binding.tvBatteryStatus.setTextColor(color(
            if (batteryIgnored) R.color.status_ok else R.color.status_warning
        ))
        binding.btnFixBattery.visibility = if (!batteryIgnored) View.VISIBLE else View.GONE
    }

    // ── Click listeners ───────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.btnFixAccessibility.setOnClickListener {
            PermissionHelper.openAccessibilitySettings(requireContext())
        }
        binding.btnFixBattery.setOnClickListener {
            PermissionHelper.openBatteryOptimizationSettings(requireContext())
        }

        binding.rowVolUpSingle.root.setOnClickListener { openPicker(ButtonKey.VOL_UP_SINGLE) }
        binding.rowVolUpDouble.root.setOnClickListener { openPicker(ButtonKey.VOL_UP_DOUBLE) }
        binding.rowVolUpLong.root.setOnClickListener { openPicker(ButtonKey.VOL_UP_LONG) }
        binding.rowVolDownSingle.root.setOnClickListener { openPicker(ButtonKey.VOL_DOWN_SINGLE) }
        binding.rowVolDownDouble.root.setOnClickListener { openPicker(ButtonKey.VOL_DOWN_DOUBLE) }
        binding.rowVolDownLong.root.setOnClickListener { openPicker(ButtonKey.VOL_DOWN_LONG) }
    }

    private fun openPicker(key: ButtonKey) {
        val current = viewModel.buttonConfigs.value[key]?.actionType ?: ActionType.NONE
        ActionPickerBottomSheet.newInstance(key, current)
            .show(childFragmentManager, "action_picker")
    }

    private fun listenForActionResult() {
        childFragmentManager.setFragmentResultListener(
            ActionPickerBottomSheet.RESULT_KEY, viewLifecycleOwner
        ) { _, bundle ->
            val key = ButtonKey.valueOf(bundle.getString(ActionPickerBottomSheet.EXTRA_BUTTON_KEY)!!)
            val type = ActionType.fromName(bundle.getString(ActionPickerBottomSheet.EXTRA_ACTION_TYPE)!!)
            val extra = bundle.getString(ActionPickerBottomSheet.EXTRA_DATA) ?: ""
            viewModel.updateButtonConfig(ButtonConfig(key, type, extra))
        }
    }

    // ── ViewModel observation ──────────────────────────────────────────────

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.buttonConfigs.collect { configs ->
                    updateRow(binding.rowVolUpSingle, configs[ButtonKey.VOL_UP_SINGLE])
                    updateRow(binding.rowVolUpDouble, configs[ButtonKey.VOL_UP_DOUBLE])
                    updateRow(binding.rowVolUpLong, configs[ButtonKey.VOL_UP_LONG])
                    updateRow(binding.rowVolDownSingle, configs[ButtonKey.VOL_DOWN_SINGLE])
                    updateRow(binding.rowVolDownDouble, configs[ButtonKey.VOL_DOWN_DOUBLE])
                    updateRow(binding.rowVolDownLong, configs[ButtonKey.VOL_DOWN_LONG])
                }
            }
        }
    }

    private fun updateRow(rowBinding: ItemButtonRowBinding, config: ButtonConfig?) {
        val type = config?.actionType ?: ActionType.NONE
        rowBinding.tvActionName.text = when {
            type == ActionType.NONE -> getString(R.string.action_none_hint)
            type == ActionType.LAUNCH_APP && config?.extraData?.isNotBlank() == true ->
                "${type.displayName}: ${config.extraData}"
            else -> type.displayName
        }
        rowBinding.tvActionName.alpha = if (type == ActionType.NONE) 0.45f else 1.0f
    }

    private fun color(resId: Int): Int =
        androidx.core.content.ContextCompat.getColor(requireContext(), resId)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
