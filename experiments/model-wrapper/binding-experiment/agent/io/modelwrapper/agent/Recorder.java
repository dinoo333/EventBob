package io.modelwrapper.agent;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Receives the calls the instrumented methods make, runs the probes, writes the trace. */
public final class Recorder implements Binding.Facts {
  private static volatile Recorder instance;

  private final Binding binding;
  private final Writer out;
  private final Map<Object, int[]> worlds = new IdentityHashMap<>();
  private final ThreadLocal<int[]> current = new ThreadLocal<>();
  private final ThreadLocal<Boolean> busy = ThreadLocal.withInitial(() -> false);
  private final ThreadLocal<String> site = new ThreadLocal<>();
  private int dropped;
  private int probeFailures;

  private Recorder(Binding binding, Path trace) throws IOException {
    this.binding = binding;
    this.out = Files.newBufferedWriter(trace, StandardCharsets.UTF_8,
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
  }

  static void start(Binding binding, Path trace) throws IOException {
    Recorder recorder = new Recorder(binding, trace);
    StringBuilder line = new StringBuilder("{\"t\":\"bound\",\"symbols\":[");
    for (int i = 0; i < binding.symbols.size(); i++) {
      line.append(i == 0 ? "" : ",").append(json(binding.symbols.get(i)));
    }
    recorder.write(line.append("]}").toString());
    instance = recorder;
    Runtime.getRuntime().addShutdownHook(new Thread(recorder::finish));
  }

  /** Called at the entry of an instrumented method. */
  public static void enter(String key, Object self, Object[] args) {
    dispatch("enter " + key, new Binding.Call(self, args, null));
  }

  /** Called before a normal return of an instrumented method. */
  public static void exit(Object result, String key, Object self, Object[] args) {
    dispatch("return " + key, new Binding.Call(self, args, result));
  }

  private static void dispatch(String key, Binding.Call call) {
    Recorder recorder = instance;
    if (recorder == null || recorder.busy.get()) {
      return;
    }
    List<Binding.Probe> probes = recorder.binding.probes.get(key);
    if (probes == null) {
      return;
    }
    recorder.busy.set(true);
    try {
      recorder.site.set(recorder.callSite());
      for (Binding.Probe probe : probes) {
        probe.on(call, recorder);
      }
    } catch (Throwable failure) {
      synchronized (recorder) {
        recorder.probeFailures++;
      }
      System.err.println("[modelwrapper] probe failed at " + key + ": " + failure);
    } finally {
      recorder.busy.set(false);
    }
  }

  private String callSite() {
    return StackWalker.getInstance().walk(frames -> frames
        .filter(f -> !f.getClassName().startsWith("io.modelwrapper."))
        .findFirst()
        .map(f -> f.getClassName() + "." + f.getMethodName()
            + (f.getLineNumber() > 0 ? ":" + f.getLineNumber() : ""))
        .orElse("?"));
  }

  private Optional<String> testFrame() {
    return StackWalker.getInstance().walk(frames -> frames
        .filter(f -> f.getClassName().endsWith("Test") && !f.getMethodName().startsWith("lambda$"))
        .reduce((nearer, outer) -> outer)
        .map(f -> f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1)
            + "#" + f.getMethodName()));
  }

  @Override
  public synchronized void world(Object key) {
    int[] world = worlds.get(key);
    if (world == null) {
      world = new int[] {worlds.size() + 1, 0};
      worlds.put(key, world);
    }
    current.set(world);
    write("{\"t\":\"world\",\"w\":" + world[0] + ",\"test\":" + json(testFrame().orElse("?")) + "}");
  }

  @Override
  public synchronized void fact(String symbol, String... ids) {
    if (!binding.symbols.contains(symbol)) {
      throw new IllegalArgumentException("symbol not declared by the binding: " + symbol);
    }
    int[] world = current.get();
    if (world == null) {
      dropped++;
      return;
    }
    StringBuilder line = new StringBuilder("{\"t\":\"fact\",\"w\":").append(world[0])
        .append(",\"seq\":").append(++world[1]).append(",\"p\":").append(json(symbol))
        .append(",\"a\":[");
    for (int i = 0; i < ids.length; i++) {
      line.append(i == 0 ? "" : ",").append(json(ids[i]));
    }
    write(line.append("],\"at\":").append(json(site.get())).append("}").toString());
  }

  @Override
  public synchronized void element(String sort, String id) {
    int[] world = current.get();
    if (world == null) {
      dropped++;
      return;
    }
    write("{\"t\":\"elem\",\"w\":" + world[0] + ",\"sort\":" + json(sort) + ",\"id\":" + json(id) + "}");
  }

  private synchronized void finish() {
    write("{\"t\":\"end\",\"dropped\":" + dropped + ",\"probeFailures\":" + probeFailures + "}");
    try {
      out.close();
    } catch (IOException e) {
      System.err.println("[modelwrapper] cannot close the trace: " + e);
    }
  }

  private void write(String line) {
    try {
      out.write(line);
      out.write('\n');
      out.flush();
    } catch (IOException e) {
      System.err.println("[modelwrapper] cannot write the trace: " + e);
    }
  }

  private static String json(String s) {
    StringBuilder b = new StringBuilder("\"");
    for (char c : s.toCharArray()) {
      if (c == '"' || c == '\\') {
        b.append('\\').append(c);
      } else if (c < 0x20) {
        b.append(String.format("\\u%04x", (int) c));
      } else {
        b.append(c);
      }
    }
    return b.append('"').toString();
  }
}
