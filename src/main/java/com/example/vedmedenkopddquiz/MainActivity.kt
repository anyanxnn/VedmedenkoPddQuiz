package com.example.vedmedenkopddquiz

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.vedmedenkopddquiz.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityMainBinding must not be null")

    // знак и название знака
    private val signs = listOf(
        R.drawable.sign_no_entry to R.string.sign_no_entry,
        R.drawable.sign_give_way to R.string.sign_give_way,
        R.drawable.sign_main_road to R.string.sign_main_road,
        R.drawable.sign_crossing to R.string.sign_crossing,
        R.drawable.sign_no_traffic to R.string.sign_no_traffic,
        R.drawable.sign_straight to R.string.sign_straight,
        R.drawable.sign_right to R.string.sign_right,
        R.drawable.sign_danger to R.string.sign_danger,
        R.drawable.sign_parking to R.string.sign_parking,
        R.drawable.sign_no_parking to R.string.sign_no_parking,
    )

    private var current = 0
    private var score = 0
    private var answered = false
    private var finished = false

    private val layouts
        get() = with(binding) { listOf(layoutAnswer1, layoutAnswer2, layoutAnswer3, layoutAnswer4) }
    private val numbers
        get() = with(binding) { listOf(tvVariantNumber1, tvVariantNumber2, tvVariantNumber3, tvVariantNumber4) }
    private val values
        get() = with(binding) { listOf(tvVariantValue1, tvVariantValue2, tvVariantValue3, tvVariantValue4) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showQuestion()

        with(binding) {
            btnAbout.setOnClickListener {
                val intent = Intent(this@MainActivity, AuthorActivity::class.java)
                startActivity(intent)
            }

            layouts.forEachIndexed { index, layout ->
                layout.setOnClickListener {
                    if (answered) return@setOnClickListener
                    answered = true
                    val isCorrect = index == current % 4
                    if (isCorrect) {
                        score++
                        markAnswerCorrect(layout, numbers[index], values[index])
                    } else {
                        markAnswerWrong(layout, numbers[index], values[index])
                    }
                    showResultMessage(isCorrect)
                }
            }

            btnSkip.setOnClickListener {
                if (finished) restart() else nextQuestion()
            }

            btnContinue.setOnClickListener {
                layoutResult.isVisible = false
                nextQuestion()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // три неправильн варианта берем из следующих знаков. правильный ставим на место current % 4
    private fun variantsFor(question: Int): List<Int> {
        val list = mutableListOf<Int>()
        for (k in 1..3) {
            list.add(signs[(question + k) % signs.size].second)
        }
        list.add(question % 4, signs[question].second)
        return list
    }

    private fun showQuestion() {
        answered = false
        finished = false
        val variants = variantsFor(current)
        with(binding) {
            tvProgress.text = getString(R.string.progress_format, current + 1, signs.size)
            tvQuestion.setText(R.string.question_title)
            ivSign.setImageResource(signs[current].first)
            ivSign.isVisible = true
            layoutVariants.isVisible = true
            layoutResult.isVisible = false
            btnSkip.setText(R.string.button_skip)
            btnSkip.isVisible = true
        }
        for (i in 0..3) {
            values[i].setText(variants[i])
            markAnswerNeutral(layouts[i], numbers[i], values[i])
        }
    }

    private fun nextQuestion() {
        current++
        if (current >= signs.size) showFinish() else showQuestion()
    }

    private fun showFinish() {
        finished = true
        with(binding) {
            ivSign.isVisible = false
            layoutVariants.isVisible = false
            layoutResult.isVisible = false
            tvProgress.text = ""
            tvQuestion.text = getString(R.string.result_format, score, signs.size)
            btnSkip.setText(R.string.button_restart)
            btnSkip.isVisible = true
        }
    }

    private fun restart() {
        current = 0
        score = 0
        showQuestion()
    }

    private fun markAnswerCorrect(
        layoutAnswer: LinearLayout,
        tvVariantNumber: TextView,
        tvVariantValue: TextView,
    ) {
        layoutAnswer.background = ContextCompat.getDrawable(
            this@MainActivity,
            R.drawable.shape_rounded_containers_correct,
        )
        tvVariantNumber.background = ContextCompat.getDrawable(
            this@MainActivity,
            R.drawable.shape_rounded_variants_correct,
        )
        tvVariantNumber.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
        tvVariantValue.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.correctAnswerColor))
    }

    private fun markAnswerWrong(
        layoutAnswer: LinearLayout,
        tvVariantNumber: TextView,
        tvVariantValue: TextView,
    ) {
        layoutAnswer.background = ContextCompat.getDrawable(
            this@MainActivity,
            R.drawable.shape_rounded_containers_wrong,
        )
        tvVariantNumber.background = ContextCompat.getDrawable(
            this@MainActivity,
            R.drawable.shape_rounded_variants_wrong,
        )
        tvVariantNumber.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.white))
        tvVariantValue.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.wrongAnswerColorVariant))
    }

    private fun markAnswerNeutral(
        layoutAnswer: LinearLayout,
        tvVariantNumber: TextView,
        tvVariantValue: TextView,
    ) {
        layoutAnswer.background = ContextCompat.getDrawable(
            this@MainActivity,
            R.drawable.shape_rounded_containers,
        )
        tvVariantNumber.apply {
            background = ContextCompat.getDrawable(
                this@MainActivity,
                R.drawable.shape_rounded_variants,
            )
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.textVariantsColor))
        }
        tvVariantValue.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.textVariantsColor))
    }

    private fun showResultMessage(isCorrect: Boolean) {
        val color: Int
        val message: String
        val icon: Drawable?

        if (isCorrect) {
            color = ContextCompat.getColor(this@MainActivity, R.color.correctAnswerColor)
            message = resources.getString(R.string.title_correct)
            icon = ContextCompat.getDrawable(this@MainActivity, R.drawable.ic_correct)
        } else {
            color = ContextCompat.getColor(this@MainActivity, R.color.wrongAnswerColor)
            message = resources.getString(R.string.title_wrong)
            icon = ContextCompat.getDrawable(this@MainActivity, R.drawable.ic_wrong)
        }

        with(binding) {
            btnSkip.isVisible = false
            btnContinue.setTextColor(color)
            layoutResult.setBackgroundColor(color)
            tvResultMessage.text = message
            ivResultIcon.setImageDrawable(icon)
            layoutResult.isVisible = true
        }
    }
}