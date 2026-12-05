package com.soc.blocks.util;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface GenerateBlockLoot {
	enum Type {
		SELF,
		SELF_SILK_TOUCH
	}

	Type value();
}
