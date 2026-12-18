package io.github.rubpy01.pwbank.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;

/** Put on a test class to get a fresh browser context and {@code Page} for every test. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(PlaywrightExtension.class)
public @interface PlaywrightTest {
}
