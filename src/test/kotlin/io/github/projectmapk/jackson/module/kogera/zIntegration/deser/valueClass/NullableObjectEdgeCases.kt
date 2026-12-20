package io.github.projectmapk.jackson.module.kogera.zIntegration.deser.valueClass

import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.deser.std.StdDeserializer
import io.github.projectmapk.jackson.module.kogera.defaultMapper
import io.github.projectmapk.jackson.module.kogera.deser.WrapsNullableValueClassDeserializer
import io.github.projectmapk.jackson.module.kogera.readValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NullableObjectEdgeCases {
    @JvmInline
    value class VC(val v: String?)

    class NullValueDeserializer : StdDeserializer<VC>(VC::class.java) {
        override fun deserialize(p: JsonParser, ctxt: DeserializationContext): VC = TODO("Not yet implemented")

        override fun getNullValue(ctxt: DeserializationContext): VC = nv

        companion object {
            val nv = VC("nv")
        }
    }

    data class NullValue(
        @field:JsonDeserialize(using = NullValueDeserializer::class)
        val nn: VC,
        @field:JsonDeserialize(using = NullValueDeserializer::class)
        val n: VC?,
    )

    @Test
    fun nullValueIsUsedPreferentially() {
        val result = defaultMapper.readValue<NullValue>("""{"nn":null,"n":null}""")
        assertEquals(NullValue(NullValueDeserializer.nv, NullValueDeserializer.nv), result)
    }

    class NullsSkipDeserializerWrapsNullable : WrapsNullableValueClassDeserializer<VC>(VC::class) {
        override fun deserialize(p: JsonParser, ctxt: DeserializationContext): VC {
            TODO("Not yet implemented")
        }

        override fun getBoxedNullValue(): VC? = null
    }

    data class NullsSkip(
        @field:JsonSetter(nulls = Nulls.SKIP)
        @field:JsonDeserialize(using = NullsSkipDeserializerWrapsNullable::class)
        val nn: VC = VC("skip"),
        @field:JsonSetter(nulls = Nulls.SKIP)
        val n: VC? = VC("skip"),
    )

    @Test
    fun `Nulls_SKIP works`() {
        val result = defaultMapper.readValue<NullsSkip>("""{"nn":null,"n":null}""")
        assertEquals(NullsSkip(), result)
    }
}
