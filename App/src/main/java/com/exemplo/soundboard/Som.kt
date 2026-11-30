package com.exemplo.soundboard

import android.content.Context
import org.json.JSONObject

/**
 * Um som da lista. Hoje só "arquivo" (embutido nos assets) é usado;
 * "url" já existe para a etapa 2 (download com cache).
 */
data class Som(
    val id: String,
    val nome: String,
    val categoria: String,
    val arquivo: String?,
    val url: String?
)

object SonsRepository {
    fun carregar(context: Context): List<Som> {
        val texto = context.assets.open("sons.json").bufferedReader().use { it.readText() }
        val lista = JSONObject(texto).getJSONArray("sons")
        return (0 until lista.length()).map { i ->
            val o = lista.getJSONObject(i)
            Som(
                id = o.getString("id"),
                nome = o.getString("nome"),
                categoria = o.optString("categoria", "Diversos"),
                arquivo = o.optString("arquivo").ifEmpty { null },
                url = o.optString("url").ifEmpty { null }
            )
        }
    }
}
