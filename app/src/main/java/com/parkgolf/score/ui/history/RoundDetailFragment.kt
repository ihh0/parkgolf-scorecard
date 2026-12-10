package com.parkgolf.score.ui.history

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.parkgolf.score.App
import com.parkgolf.score.R
import com.parkgolf.score.data.ParkGolfRepository
import com.parkgolf.score.databinding.FragmentRoundDetailBinding
import com.parkgolf.score.domain.ScoreEditor
import com.parkgolf.score.domain.model.Round
import com.parkgolf.score.ui.common.ScorecardSharer
import com.parkgolf.score.ui.common.ScoreTable
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RoundDetailFragment : Fragment(R.layout.fragment_round_detail) {
    private var binding: FragmentRoundDetailBinding? = null
    private lateinit var repo: ParkGolfRepository
    private var round: Round? = null
    private val editedFormat = SimpleDateFormat("M월 d일 HH:mm", Locale.KOREA)

    // API 28↓ 갤러리 저장용 저장소 권한 요청. 허용되면 바로 저장한다.
    private val storagePerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) saveImageToGallery()
        else toast(getString(R.string.save_image_permission_denied))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentRoundDetailBinding.bind(view)
        binding = b
        b.topBar.tvBarTitle.text = getString(R.string.title_round_detail)
        b.topBar.btnBack.setOnClickListener { findNavController().popBackStack() }
        repo = App.repo(requireActivity().application)
        val roundId = findNavController().previousBackStackEntry
            ?.savedStateHandle?.get<Long>("roundId")
            ?: run { findNavController().popBackStack(); return }

        viewLifecycleOwner.lifecycleScope.launch {
            val loaded = repo.getRound(roundId)
                ?: run { findNavController().popBackStack(); return@launch }
            round = loaded
            render(loaded)
        }
    }

    private fun render(r: Round) {
        val b = binding ?: return
        ScoreTable.render(b.tableGrid, r) { holeIndex ->
            HoleScoreEditDialog.show(requireContext(), layoutInflater, r, holeIndex) { newScores ->
                onHoleEdited(holeIndex, newScores)
            }
        }
        b.topBar.btnBarAction.apply {
            setImageResource(R.drawable.ic_share)
            contentDescription = getString(R.string.share)
            isVisible = true
            setOnClickListener { showShareMenu() }
        }
        val edited = r.lastEditedAt
        if (edited != null) {
            b.tvEditStatus.text = getString(R.string.record_edited_at, editedFormat.format(Date(edited)))
            b.tvEditStatus.isVisible = true
        } else {
            b.tvEditStatus.isVisible = false
        }
    }

    // 공유 아이콘 탭 → '이미지 저장' / '공유하기' 선택 창.
    private fun showShareMenu() {
        if (round == null) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.share)
            .setItems(arrayOf(getString(R.string.save_image), getString(R.string.share_action))) { _, which ->
                when (which) {
                    0 -> onSaveImage()
                    1 -> round?.let { ScorecardSharer.share(requireContext(), it) }
                }
            }
            .show()
    }

    private fun onSaveImage() {
        // API 29+는 권한 없이 저장, 그 이하만 저장소 권한을 확인·요청한다.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            saveImageToGallery()
        } else {
            storagePerm.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    private fun saveImageToGallery() {
        val r = round ?: return
        val ok = ScorecardSharer.saveToGallery(requireContext(), r)
        toast(getString(if (ok) R.string.save_image_done else R.string.save_image_failed))
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private fun onHoleEdited(holeIndex: Int, newScores: List<Int>) {
        var r = round ?: return
        // 변경점이 없으면 저장·'수정됨' 상태줄 갱신을 건너뛴다.
        val unchanged = newScores.indices.all { p -> r.scores[p][holeIndex] == newScores[p] }
        if (unchanged) return
        newScores.forEachIndexed { p, v -> r = ScoreEditor.set(r, p, holeIndex, v) }
        r = r.copy(lastEditedAt = System.currentTimeMillis())
        round = r
        viewLifecycleOwner.lifecycleScope.launch {
            repo.saveRound(r)
            render(r)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
