package com.soc.datagen;

import com.soc.SocWars;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import static java.lang.reflect.Modifier.isStatic;

public class SocWarsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		final FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(SocWarsModelProvider::new);
		pack.addProvider(SocWarsBlockLootTableProvider::new);
	}

	@SuppressWarnings("unchecked")
	public static <A extends Annotation, F> void forAnnotatedFieldInClass(Class<?> containingClass, Class<A> annotationClass, Class<F> fieldClass, BiConsumer<F, A> fieldConsumer) {
		getAnnotatedFieldsOfType(containingClass, annotationClass, fieldClass).forEach(field -> {
			try {
				final F fieldValue = (F)field.get(null);
				final A annotationValue = field.getAnnotation(annotationClass);

				fieldConsumer.accept(fieldValue, annotationValue);
			} catch (Exception e) {
				SocWars.LOGGER.warn("Data generation falied for field {} in class {}: {}", field.getName(), containingClass.getName(), e.getMessage());
			}
		});
	}

	public static <A extends Annotation, F> Stream<Field> getAnnotatedFieldsOfType(Class<?> containingClass, Class<A> annotationClass, Class<F> fieldClass) {
		return Arrays.stream(containingClass.getDeclaredFields()).filter(field ->
				isStatic(field.getModifiers()) &&
				field.canAccess(null) &&
				field.isAnnotationPresent(annotationClass) &&
				fieldClass.isAssignableFrom(field.getType())
		);
	}
}
