package com.parkgolf.score.ui.settings

import android.content.res.ColorStateList
import android.graphics.Color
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

        // 스위치 색: ON은 현재 컬러 테마(parkPrimary), OFF는 바 색을 앱 바탕색(parkBackground)으로
        // 두고 버튼(thumb)은 그보다 살짝 진하게 하여 구분이 잘 되게 한다(기본 Material 보라색 고정 방지).
        val switchOn = MaterialColors.getColor(binding.switchPinchZoom, R.attr.parkPrimary)
        val offTrack = MaterialColors.getColor(binding.switchPinchZoom, R.attr.parkBackground)
        val offThumb = ColorUtils.blendARGB(offTrack, Color.BLACK, 0.15f) // 바탕색보다 살짝 진하게
        val switchStates = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked),
        )
        binding.switchPinchZoom.thumbTintList =
            ColorStateList(switchStates, intArrayOf(switchOn, offThumb))
        binding.switchPinchZoom.trackTintList = ColorStateList(
            switchStates,
            intArrayOf(ColorUtils.setAlphaComponent(switchOn, 0x66), offTrack),
        )
        binding.switchPinchZoom.isChecked = store.pinchZoomEnabled
        binding.switchPinchZoom.setOnCheckedChangeListener { _, checked ->
            store.pinchZoomEnabled = checked
        }
        binding.switchSound.thumbTintList =
            ColorStateList(switchStates, intArrayOf(switchOn, offThumb))
        binding.switchSound.trackTintList = ColorStateList(
            switchStates,
            intArrayOf(ColorUtils.setAlphaComponent(switchOn, 0x66), offTrack),
        )
        binding.switchSound.isChecked = store.soundEnabled
        binding.switchSound.setOnCheckedChangeListener { _, checked ->
            store.soundEnabled = checked
        }
        binding.etDefaultName.setText(store.defaultPlayerName)
        binding.etDefaultName.doAfterTextChanged { text ->
            val name = text?.toString()?.trim().orEmpty()
            store.defaultPlayerName = if (name.isEmpty()) SettingsStore.DEFAULT_NAME else name
        }
    }
}
