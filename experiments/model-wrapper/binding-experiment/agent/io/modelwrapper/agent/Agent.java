package io.modelwrapper.agent;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.CodeBuilder;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeTransform;
import java.lang.classfile.MethodModel;
import java.lang.classfile.MethodTransform;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.ReturnInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.AccessFlag;
import java.nio.file.Path;
import java.security.ProtectionDomain;
import java.util.List;
import java.util.function.Consumer;

/**
 * Java agent of the binding experiment. Usage: {@code -javaagent:agent.jar=<binding class>,<trace file>}.
 * It adds a call to {@link Recorder} at the entry and at each normal return of every bound method.
 */
public final class Agent {
  private static final ClassDesc RECORDER = ClassDesc.of(Recorder.class.getName());
  private static final ClassDesc OBJECT = ConstantDescs.CD_Object;
  private static final MethodTypeDesc ENTER = MethodTypeDesc.of(ConstantDescs.CD_void,
      ConstantDescs.CD_String, OBJECT, OBJECT.arrayType());
  private static final MethodTypeDesc EXIT = MethodTypeDesc.of(ConstantDescs.CD_void,
      OBJECT, ConstantDescs.CD_String, OBJECT, OBJECT.arrayType());

  private Agent() {
  }

  /** Agent entry point. */
  public static void premain(String options, Instrumentation instrumentation) throws Exception {
    String[] parts = options.split(",", 2);
    Binding binding = new Binding();
    @SuppressWarnings("unchecked")
    Consumer<Binding> source = (Consumer<Binding>) Class.forName(parts[0])
        .getDeclaredConstructor().newInstance();
    source.accept(binding);
    Recorder.start(binding, Path.of(parts[1]));
    instrumentation.addTransformer(new ClassFileTransformer() {
      @Override
      public byte[] transform(ClassLoader loader, String name, Class<?> redefined,
                              ProtectionDomain domain, byte[] bytes) {
        List<String> methods = name == null ? null : binding.methodsByClass.get(name.replace('/', '.'));
        if (methods == null) {
          return null;
        }
        try {
          return instrument(bytes, name.replace('/', '.'), methods);
        } catch (Throwable failure) {
          System.err.println("[modelwrapper] cannot instrument " + name + ": " + failure);
          return null;
        }
      }
    });
  }

  private static byte[] instrument(byte[] bytes, String className, List<String> methods) {
    ClassFile classFile = ClassFile.of();
    ClassModel model = classFile.parse(bytes);
    ClassTransform transform = (builder, element) -> {
      if (element instanceof MethodModel method
          && methods.contains(method.methodName().stringValue())
          && method.code().isPresent()) {
        builder.transformMethod(method, MethodTransform.transformingCode(probe(className, method)));
      } else {
        builder.with(element);
      }
    };
    return classFile.transformClass(model, transform);
  }

  private static CodeTransform probe(String className, MethodModel method) {
    String name = method.methodName().stringValue();
    String key = className + " " + name;
    boolean isStatic = method.flags().has(AccessFlag.STATIC);
    boolean isConstructor = name.equals("<init>");
    MethodTypeDesc type = method.methodTypeSymbol();
    return new CodeTransform() {
      @Override
      public void atStart(CodeBuilder code) {
        code.loadConstant(key);
        self(code, isStatic || isConstructor);
        arguments(code);
        code.invokestatic(RECORDER, "enter", ENTER);
      }

      @Override
      public void accept(CodeBuilder code, CodeElement element) {
        if (element instanceof ReturnInstruction ret) {
          if (ret.opcode() == Opcode.ARETURN) {
            code.dup();
          } else {
            code.aconst_null();
          }
          code.loadConstant(key);
          self(code, isStatic);
          arguments(code);
          code.invokestatic(RECORDER, "exit", EXIT);
        }
        code.with(element);
      }

      private void self(CodeBuilder code, boolean absent) {
        if (absent) {
          code.aconst_null();
        } else {
          code.aload(0);
        }
      }

      /** Pushes the arguments as an Object[]; a primitive argument is reported as null. */
      private void arguments(CodeBuilder code) {
        int count = type.parameterCount();
        code.loadConstant(count);
        code.anewarray(OBJECT);
        int slot = isStatic ? 0 : 1;
        for (int i = 0; i < count; i++) {
          ClassDesc parameter = type.parameterType(i);
          code.dup();
          code.loadConstant(i);
          if (parameter.isPrimitive()) {
            code.aconst_null();
          } else {
            code.aload(slot);
          }
          code.aastore();
          slot += parameter.equals(ConstantDescs.CD_long) || parameter.equals(ConstantDescs.CD_double)
              ? 2 : 1;
        }
      }
    };
  }
}
