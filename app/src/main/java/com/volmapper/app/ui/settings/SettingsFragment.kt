package com.volmapper.app.ui.settings

import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.volmapper.app.R
import com.volmapper.app.databinding.FragmentSettingsBinding
import com.volmapper.app.models.AppSettings
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()
    private var currentSettings = AppSettings()
    private var isUpdating = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeSettings()
    }

    private fun observeSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.appSettings.collect { settings ->
                    currentSettings = settings
                    applyToUI(settings)
                }
            }
        }
    }

    private fun applyToUI(s: AppSettings) {
        isUpdating = true
        binding.switchStartOnBoot.isChecked = s.startOnBoot
        binding.switchVibrate.isChecked = s.vibrateOnAction
        binding.switchSound.isChecked = s.soundFeedback
        binding.sliderDoubleDelay.value = s.doublePressDelayMs.toFloat()
        binding.sliderLongDuration.value = s.longPressDurationMs.toFloat()
        updateDelayLabel(s.doublePressDelayMs)
        updateLongLabel(s.longPressDurationMs)
        isUpdating = false
    }

    private fun setupListeners() {
        binding.switchStartOnBoot.setOnCheckedChangeListener { _, checked ->
            if (!isUpdating) save(currentSettings.copy(startOnBoot = checked))
        }
        binding.switchVibrate.setOnCheckedChangeListener { _, checked ->
            if (!isUpdating) save(currentSettings.copy(vibrateOnAction = checked))
        }
        binding.switchSound.setOnCheckedChangeListener { _, checked ->
            if (!isUpdating) save(currentSettings.copy(soundFeedback = checked))
        }
        binding.sliderDoubleDelay.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val ms = value.toLong()
                updateDelayLabel(ms)
                save(currentSettings.copy(doublePressDelayMs = ms))
            }
        }
        binding.sliderLongDuration.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val ms = value.toLong()
                updateLongLabel(ms)
                save(currentSettings.copy(longPressDurationMs = ms))
            }
        }
        binding.btnExport.setOnClickListener { exportSettings() }
        binding.btnImport.setOnClickListener { importSettings() }
        binding.btnReset.setOnClickListener { confirmReset() }
    }

    private fun updateDelayLabel(ms: Long) {
        binding.tvDoubleDelayValue.text = getString(R.string.setting_ms_value, ms)
    }

    private fun updateLongLabel(ms: Long) {
        binding.tvLongDurationValue.text = getString(R.string.setting_ms_value, ms)
    }

    private fun save(settings: AppSettings) {
        currentSettings = settings
        viewModel.updateSettings(settings)
    }

    private fun exportSettings() {
        viewModel.exportToJson { json ->
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.export_title)
                .setMessage(json)
                .setPositiveButton(android.R.string.copy) { _, _ ->
                    val clipboard = requireContext()
                        .getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                    clipboard.setPrimaryClip(
                        android.content.ClipData.newPlainText("VolumeMapper Config", json)
                    )
                    Toast.makeText(requireContext(), R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun importSettings() {
        val etInput = EditText(requireContext()).apply {
            hint = getString(R.string.import_hint)
            minLines = 4
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.import_title)
            .setView(etInput)
            .setPositiveButton(R.string.import_action) { _, _ ->
                val json = etInput.text.toString().trim()
                if (json.isNotEmpty()) {
                    viewModel.importFromJson(json) {
                        Toast.makeText(requireContext(), R.string.import_success, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirmReset() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.reset_title)
            .setMessage(R.string.reset_message)
            .setPositiveButton(R.string.reset_confirm) { _, _ ->
                viewModel.resetAll {
                    Toast.makeText(requireContext(), R.string.reset_done, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
