package io.eventbob.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares the interceptor name of an {@link Interceptor} class.
 *
 * <p>An aspect lists interceptors by this name. A class declares exactly one interceptor name.
 * </p>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface InterceptorName {
  /**
   * The interceptor name.
   *
   * @return the interceptor name
   */
  String value();
}
