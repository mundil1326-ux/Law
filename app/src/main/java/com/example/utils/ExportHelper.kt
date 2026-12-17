package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.model.AppLanguage
import com.example.model.CadetRank
import com.example.model.UserProgress
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {
    fun buildResultJson(progress: UserProgress): String {
        val learnedCount = progress.leitnerBoxes.count { it.value >= 3 }
        val accuracy = if (progress.totalQuizAnswered > 0) {
            (progress.totalQuizCorrect * 100) / progress.totalQuizAnswered
        } else 0
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return JSONObject().apply {
            put("cadetName", progress.cadetName)
            put("xp", progress.xp)
            put("wordsLearned", learnedCount)
            put("quizAccuracy", accuracy)
            put("gamesPlayed", progress.gamesPlayed)
            put("exportedAt", dateStr)
        }.toString(2)
    }

    fun shareJsonResults(context: Context, progress: UserProgress) {
        val json = buildResultJson(progress)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "lawforce_results_${System.currentTimeMillis()}.json")
        file.writeText(json)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, json)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Results"))
    }

    fun shareCertificatePng(context: Context, progress: UserProgress, language: AppLanguage) {
        val width = 1400
        val height = 980
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep Navy gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0A1224"), Color.parseColor("#112144"), Color.parseColor("#0A1224")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Outer gold border & inner cyan border
        val goldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.parseColor("#FBBF24")
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 28f, 28f, goldBorder)

        val cyanBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#22D3EE")
        }
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 20f, 20f, cyanBorder)

        // Draw Shield Emblem top center
        val shieldPath = Path().apply {
            moveTo(700f, 92f)
            lineTo(760f, 114f)
            lineTo(760f, 164f)
            quadTo(760f, 202f, 700f, 224f)
            quadTo(640f, 202f, 640f, 164f)
            lineTo(640f, 114f)
            close()
        }
        val shieldFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
        }
        val shieldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.parseColor("#22D3EE")
        }
        canvas.drawPath(shieldPath, shieldFill)
        canvas.drawPath(shieldPath, shieldStroke)

        // Text helper
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }

        centerPaint.color = Color.parseColor("#22D3EE")
        centerPaint.textSize = 26f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("LAWFORCE ENGLISH ACADEMY", 700f, 275f, centerPaint)

        centerPaint.color = Color.parseColor("#FBBF24")
        centerPaint.textSize = 54f
        canvas.drawText("CERTIFICATE OF COMPLETION", 700f, 345f, centerPaint)

        centerPaint.color = Color.parseColor("#CBD5E1")
        centerPaint.textSize = 28f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("This independent training certificate is awarded to", 700f, 415f, centerPaint)

        centerPaint.color = Color.WHITE
        centerPaint.textSize = 62f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(progress.cadetName.ifBlank { "Cadet" }, 700f, 500f, centerPaint)

        val linePaint = Paint().apply {
            color = Color.parseColor("#3B82F6")
            strokeWidth = 4f
        }
        canvas.drawLine(360f, 524f, 1040f, 524f, linePaint)

        val rank = CadetRank.forXp(progress.xp)
        val accuracy = if (progress.totalQuizAnswered > 0) (progress.totalQuizCorrect * 100) / progress.totalQuizAnswered else 0
        val words = progress.leitnerBoxes.count { it.value >= 3 }

        centerPaint.color = Color.parseColor("#E2E8F0")
        centerPaint.textSize = 28f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText(
            "For completing English for Law Enforcement Cadets modules",
            700f, 590f, centerPaint
        )

        centerPaint.color = Color.parseColor("#22D3EE")
        centerPaint.textSize = 32f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(
            "Rank: ${rank.title.get(language)}  •  ${progress.xp} XP  •  $words Words Mastered  •  $accuracy% Quiz Accuracy",
            700f, 665f, centerPaint
        )

        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        centerPaint.color = Color.parseColor("#94A3B8")
        centerPaint.textSize = 24f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText("Issued: $dateStr", 700f, 770f, centerPaint)

        centerPaint.textSize = 20f
        canvas.drawText(
            "Educational purposes only. Not an official publication of any state body.",
            700f, 885f, centerPaint
        )

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "lawforce_certificate_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Certificate"))
    }
}
