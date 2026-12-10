package io.modelwrapper.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The probes of a binding: which method of which class reports which facts. Experiment code. */
public final class Binding {

  /** One observed moment of a method: its entry or its normal return. */
  public record Call(Object self, Object[] args, Object result) {
    /** Argument {@code i}, cast to the type the binding expects. */
    @SuppressWarnings("unchecked")
    public <T> T arg(int i) {
      return (T) args[i];
    }
  }

  /** Reports the facts of one call. */
  @FunctionalInterface
  public interface Probe {
    void on(Call call, Facts facts) throws Exception;
  }

  /** Where a probe reports to. */
  public interface Facts {
    /** Makes the world of {@code key} current for this thread, creating it on first use. */
    void world(Object key);

    /** Records that {@code symbol} holds for {@code ids} in the current world, from now on. */
    void fact(String symbol, String... ids);

    /** Records that {@code id} is an element of {@code sort} in the current world. */
    void element(String sort, String id);
  }

  final Map<String, List<Probe>> probes = new HashMap<>();
  final Map<String, List<String>> methodsByClass = new HashMap<>();
  final List<String> symbols = new ArrayList<>();

  /** Names the theory symbols this binding reports. A fact of any other symbol is rejected. */
  public Binding symbols(String... names) {
    symbols.addAll(List.of(names));
    return this;
  }

  /** Runs {@code probe} when a method of that name is entered. A constructor has no self yet. */
  public Binding onEnter(String className, String method, Probe probe) {
    return add("enter", className, method, probe);
  }

  /** Runs {@code probe} when a method of that name returns normally. */
  public Binding onReturn(String className, String method, Probe probe) {
    return add("return", className, method, probe);
  }

  private Binding add(String when, String className, String method, Probe probe) {
    probes.computeIfAbsent(when + " " + className + " " + method, k -> new ArrayList<>()).add(probe);
    methodsByClass.computeIfAbsent(className, k -> new ArrayList<>()).add(method);
    return this;
  }
}
