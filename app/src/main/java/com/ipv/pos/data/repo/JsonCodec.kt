package com.ipv.pos.data.repo

/**
 * Codec JSON mínimo para payloads de outbox/audit/settings.
 * No usamos kotlinx.serialization plugin en entidades Room (pesaría en APK y
 * complica el esquema); cuando llegue la Fase 2 de sync se revisará si conviene
 * migrar a @Serializable. Escapa correctamente strings y soporta null/Boolean/
 * Number/String/List/Map de forma determinista.
 */
object JsonCodec {

    fun encode(value: Any?): String = when (value) {
        null -> "null"
        is String -> quote(value)
        is Boolean, is Byte, is Short, is Int, is Long, is Float, is Double -> value.toString()
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { (k, v) ->
            "${quote(k.toString())}:${encode(v)}"
        }
        is Iterable<*> -> value.joinToString(",", "[", "]") { encode(it) }
        is Array<*> -> value.joinToString(",", "[", "]") { encode(it) }
        else -> quote(value.toString())
    }

    private fun quote(s: String): String = buildString(s.length + 2) {
        append('"')
        for (c in s) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
            }
        }
        append('"')
    }
}
