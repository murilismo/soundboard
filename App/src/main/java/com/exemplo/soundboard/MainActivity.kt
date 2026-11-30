package com.exemplo.soundboard

import android.app.Activity
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var soundPool: SoundPool
    private val poolIds = mutableMapOf<String, Int>()   // id do som -> id no SoundPool
    private val prontos = mutableSetOf<Int>()            // ids do SoundPool já carregados

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) prontos.add(sampleId)
        }

        val sons = SonsRepository.carregar(this)
        sons.forEach { som ->
            som.arquivo?.let { caminho ->
                assets.openFd(caminho).use { fd ->
                    poolIds[som.id] = soundPool.load(fd, 1)
                }
            }
        }

        setContentView(montarTela(sons))
    }

    private fun montarTela(sons: List<Som>): ScrollView {
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }

        sons.groupBy { it.categoria }.forEach { (categoria, grupo) ->
            raiz.addView(TextView(this).apply {
                text = categoria
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setPadding(dp(4), dp(16), dp(4), dp(8))
            })

            val grade = GridLayout(this).apply { columnCount = 2 }
            grupo.forEach { som ->
                grade.addView(Button(this).apply {
                    text = som.nome
                    isAllCaps = false
                    setOnClickListener { tocar(som) }
                }, GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
                ).apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }
            raiz.addView(grade)
        }

        return ScrollView(this).apply { addView(raiz) }
    }

    private fun tocar(som: Som) {
        val id = poolIds[som.id]
        if (id == null || id !in prontos) {
            Toast.makeText(this, "Som ainda não está disponível", Toast.LENGTH_SHORT).show()
            return
        }
        soundPool.play(id, 1f, 1f, 1, 0, 1f)
    }

    private fun dp(valor: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, valor.toFloat(), resources.displayMetrics
        ).toInt()

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}
