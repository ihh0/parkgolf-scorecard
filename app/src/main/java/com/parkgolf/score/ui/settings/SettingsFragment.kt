package com.parkgolf.score.ui.settings

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.color.MaterialColors
import com.parkgolf.score.App
import com.parkgolf.score.R
import com.parkgolf.score.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentSettingsBinding.bind(view)
        val store = App.settings(requireActivity().application)

        binding.topBar.tvBarTitle.text = getString(R.string.title_settings)
        binding.topBar.btnBack.setOnClickListener { findNavController().popBackStack() }

        val rows = mapOf(
            ThemeKey.GREEN to Pair(binding.rowGreen, binding.checkGreen),
            ThemeKey.BLUE to Pair(binding.rowBlue, binding.checkBlue),
            ThemeKey.ORANGE to Pair(binding.rowOrange, binding.checkOrange),
            ThemeKey.PURPLE to Pair(binding.rowPurple, binding.checkPurple),
        )
        val current = store.themeKey
        rows.forEach { (key, pair) ->
            val (row, check) = pair
            val selected = key == current
            check.isVisible = selected
            row.setBackgroundResource(
                if (selected) R.drawable.bg_theme_selected else R.drawable.bg_card
            )
            row.setOnClickListener {
                if (store.themeKey != key) {
                    store.themeKey = key
                    requireActivity().recreate()
                }
            }
        }

        val fontRows = mapOf(
            FontScaleKey.NORMAL to Pair(binding.rowFontNormal, binding.checkFontNormal),
            FontScaleKey.LARGE to Pair(binding.rowFontLarge, binding.checkFontLarge),
            FontScaleKey.XLARGE to Pair(binding.rowFontXlarge, binding.checkFontXlarge),
            FontScaleKey.XXLARGE to Pair(binding.rowFontXxlarge, binding.checkFontXxlarge),
            FontScaleKey.XXXLARGE to Pair(binding.rowFontXxxlarge, binding.checkFontXxxlarge),
            FontScaleKey.XXXXLARGE to Pair(binding.rowFontXxxxlarge, binding.checkFontXxxxlarge),
        )
        val currentFont = store.fontScaleKey
        fontRows.forEach { (key, pair) ->
            val (row, check) = pair
            val selected = key == currentFont
            check.isVisible = selected
            row.setBackgroundResource(
                if (selected) R.drawable.bg_theme_selected else R.drawable.bg_card
            )
            row.setOnClickListener {
                if (store.fontScaleKey != key) {
                    store.fontScaleKey = key
                    requireActivity().recreate()
                }
            }
        }

        // 스위치 색을 현재 컬러 테마(parkPrimary)에 맞춘다(기본 Material 보라색 고정 방지).
        val switchOn = MaterialColors.getColor(binding.switchPinchZoom, R.attr.parkPrimary)
        val switchOff = MaterialColors.getColor(binding.switchPinchZoom, R.attr.parkMutedForeground)
        val switchStates = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked),
        )
        binding.switchPinchZoom.thumbTintList =
            ColorStateList(switchStates, intArrayOf(switchOn, switchOff))
        binding.switchPinchZoom.trackTintList = ColorStateList(
            switchStates,
            intArrayOf(
                ColorUtils.setAlphaComponent(switchOn, 0x66),
                ColorUtils.setAlphaComponent(switchOff, 0x44),
            ),
        )
        binding.switchPinchZoom.isChecked = store.pinchZoomEnabled
        binding.switchPinchZoom.setOnCheckedChangeListener { _, checked ->
            store.pinchZoomEnabled = checked
        }
        binding.etDefaultName.setText(store.defaultPlayerName)
        binding.etDefaultName.doAfterTextChanged { text ->
            val name = text?.toString()?.trim().orEmpty()
            store.defaultPlayerName = if (name.isEmpty()) SettingsStore.DEFAULT_NAME else name
        }
    }
}
