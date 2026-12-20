package io.github.projectmapk.jackson.module.kogera.zIntegration.deser.valueClass.defaultArgument

import com.fasterxml.jackson.annotation.JsonCreator
import io.github.projectmapk.jackson.module.kogera.defaultMapper
import io.github.projectmapk.jackson.module.kogera.readValue
import io.github.projectmapk.jackson.module.kogera.zIntegration.deser.valueClass.NullablePrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NullablePrimitiveTest {
    data class ByConstructor(
        val nnNn: NullablePrimitive = NullablePrimitive(1),
        val nnN: NullablePrimitive = NullablePrimitive(null),
        val nNn: NullablePrimitive? = NullablePrimitive(2),
        val nN: NullablePrimitive? = null,
    )

    @Test
    fun byConstructorTest() {
        assertEquals(ByConstructor(), defaultMapper.readValue<ByConstructor>("{}"))
        assertEquals(
            ByConstructor(nnN = NullablePrimitive(5)),
            defaultMapper.readValue<ByConstructor>("""{"nnN":5}"""),
        )
    }

    data class ByFactory(
        val nnNn: NullablePrimitive = NullablePrimitive(1),
        val nnN: NullablePrimitive = NullablePrimitive(null),
        val nNn: NullablePrimitive? = NullablePrimitive(2),
        val nN: NullablePrimitive? = null,
    ) {
        companion object {
            @JvmStatic
            @JsonCreator
            fun creator(
                nnNn: NullablePrimitive = NullablePrimitive(1),
                nnN: NullablePrimitive = NullablePrimitive(null),
                nNn: NullablePrimitive? = NullablePrimitive(2),
                nN: NullablePrimitive? = null,
            ) = ByFactory(nnNn, nnN, nNn, nN)
        }
    }

    @Test
    fun byFactoryTest() {
        assertEquals(ByFactory.creator(), defaultMapper.readValue<ByFactory>("{}"))
        assertEquals(
            ByFactory.creator(nnN = NullablePrimitive(5)),
            defaultMapper.readValue<ByFactory>("""{"nnN":5}"""),
        )
    }
}
