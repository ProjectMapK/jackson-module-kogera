package io.github.projectmapk.jackson.module.kogera.deser.valueInstantiator.creator

import com.fasterxml.jackson.databind.util.ClassUtil
import io.github.projectmapk.jackson.module.kogera.ReflectionCache
import io.github.projectmapk.jackson.module.kogera.ValueClassBoxConverter
import io.github.projectmapk.jackson.module.kogera.call
import io.github.projectmapk.jackson.module.kogera.defaultConstructorMarker
import io.github.projectmapk.jackson.module.kogera.deser.valueInstantiator.argumentBucket.ArgumentBucket
import io.github.projectmapk.jackson.module.kogera.deser.valueInstantiator.argumentBucket.BucketGenerator
import io.github.projectmapk.jackson.module.kogera.deser.valueInstantiator.calcMaskSize
import io.github.projectmapk.jackson.module.kogera.getDeclaredConstructorBy
import io.github.projectmapk.jackson.module.kogera.jmClass.JmClass
import io.github.projectmapk.jackson.module.kogera.jmClass.JmValueParameter
import java.lang.reflect.Constructor

internal class ConstructorValueCreator<T : Any>(
    private val constructor: Constructor<T>,
    declaringJmClass: JmClass,
    cache: ReflectionCache,
) : ValueCreator<T>() {
    private val declaringClass: Class<T> = constructor.declaringClass

    override val isAccessible: Boolean = constructor.isAccessible
    override val callableName: String get() = constructor.name
    override val valueParameters: List<JmValueParameter>
    override val bucketGenerator: BucketGenerator
    private val defaultArgumentConverters: List<ValueClassBoxConverter<Any?, Any>?>

    init {
        // To prevent the call from failing, save the initial value and then rewrite the flag.
        ClassUtil.checkAndFixAccess(constructor, false)

        valueParameters = declaringJmClass.findJmConstructor(constructor)!!.valueParameters
        val rawTypes = constructor.parameterTypes.asList()
        bucketGenerator = BucketGenerator(
            rawTypes,
            valueParameters,
            valueParameters.mapToConverters(rawTypes, cache),
        )
        defaultArgumentConverters = valueParameters.mapToDefaultConverters(rawTypes, cache)
    }

    private val defaultConstructor: Constructor<T> by lazy {
        val maskSize = calcMaskSize(constructor.parameters.size)

        @Suppress("UNCHECKED_CAST")
        val defaultTypes = constructor.parameterTypes.let {
            val parameterSize = it.size
            val temp = it.copyOf(parameterSize + maskSize + 1)
            valueParameters.mapToDefaultParameterTypes(it.asList(), cache)
                .forEachIndexed { index, type -> temp[index] = type }
            for (i in 0 until maskSize) {
                temp[it.size + i] = Int::class.java
            }
            temp[parameterSize + maskSize] = defaultConstructorMarker

            temp
        } as Array<Class<*>>

        declaringClass.getDeclaredConstructorBy(defaultTypes).apply {
            ClassUtil.checkAndFixAccess(this, false)
        }
    }

    override fun callBy(args: ArgumentBucket): T = if (args.isFullInitialized) {
        constructor.call(args.arguments)
    } else {
        val valueParameterSize = args.valueParameterSize
        val maskSize = args.masks.size

        // +1 for DefaultConstructorMarker
        val defaultArgs = args.arguments.copyOf(valueParameterSize + maskSize + 1)
        for (i in 0 until valueParameterSize) {
            val converter = defaultArgumentConverters[i] ?: continue
            defaultArgs[i] = converter.convert(defaultArgs[i])
        }
        for (i in 0 until maskSize) {
            defaultArgs[i + valueParameterSize] = args.masks[i]
        }

        defaultConstructor.call(defaultArgs)
    }
}
