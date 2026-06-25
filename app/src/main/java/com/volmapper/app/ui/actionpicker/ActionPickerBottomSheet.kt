package com.volmapper.app.ui.actionpicker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.volmapper.app.actions.ActionType
import com.volmapper.app.databinding.BottomSheetActionPickerBinding
import com.volmapper.app.models.ButtonKey
import com.volmapper.app.ui.apppicker.AppPickerBottomSheet

class ActionPickerBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetActionPickerBinding? = null
    private val binding get() = _binding!!

    private lateinit var buttonKey: ButtonKey
    private lateinit var currentAction: ActionType

    companion object {
        const val RESULT_KEY = "action_picker_result"
        const val EXTRA_BUTTON_KEY = "button_key"
        const val EXTRA_ACTION_TYPE = "action_type"
        const val EXTRA_DATA = "extra_data"

        private const val ARG_BUTTON_KEY = "arg_button_key"
        private const val ARG_CURRENT_ACTION = "arg_current_action"

        fun newInstance(buttonKey: ButtonKey, currentAction: ActionType): ActionPickerBottomSheet =
            ActionPickerBottomSheet().apply {
                arguments = bundleOf(
                    ARG_BUTTON_KEY to buttonKey.name,
                    ARG_CURRENT_ACTION to currentAction.name
                )
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buttonKey = ButtonKey.valueOf(requireArguments().getString(ARG_BUTTON_KEY)!!)
        currentAction = ActionType.fromName(requireArguments().getString(ARG_CURRENT_ACTION)!!)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetActionPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvActionPickerTitle.text = buttonKey.displayName

        val items = buildActionItems()
        binding.rvActions.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ActionPickerAdapter(items, currentAction) { selectedType ->
                onActionSelected(selectedType, "")
            }
        }

        // Listen for app selection from the nested app picker
        childFragmentManager.setFragmentResultListener(
            AppPickerBottomSheet.RESULT_KEY, viewLifecycleOwner
        ) { _, bundle ->
            val packageName = bundle.getString(AppPickerBottomSheet.EXTRA_PACKAGE, "")
            onActionSelected(ActionType.LAUNCH_APP, packageName)
        }
    }

    private fun onActionSelected(type: ActionType, extraData: String) {
        if (type == ActionType.LAUNCH_APP && extraData.isEmpty()) {
            // Show app picker as a child sheet
            AppPickerBottomSheet().show(childFragmentManager, "app_picker")
            return
        }

        setFragmentResult(
            RESULT_KEY,
            bundleOf(
                EXTRA_BUTTON_KEY to buttonKey.name,
                EXTRA_ACTION_TYPE to type.name,
                EXTRA_DATA to extraData
            )
        )
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
