// JNI bridge between de.folio.djvupdf.Decoder and the conversion core.
#include <jni.h>
#include <stdexcept>
#include <string>
#include "converter.h"

namespace {
struct Pending {};  // a Java exception is already set

std::string utf(JNIEnv *env, jstring s) {
  if (!s) return std::string();
  const char *c = env->GetStringUTFChars(s, nullptr);
  if (!c) throw Pending{};
  std::string r(c);
  env->ReleaseStringUTFChars(s, c);
  return r;
}

// Java's modified UTF-8 cannot carry arbitrary bytes; build strings from UTF-16.
jstring jstr(JNIEnv *env, const std::string &s) {
  std::u16string u;
  size_t i = 0;
  while (i < s.size()) {
    unsigned char c = s[i];
    uint32_t cp;
    int extra;
    if (c < 0x80) { cp = c; extra = 0; }
    else if ((c & 0xE0) == 0xC0) { cp = c & 0x1F; extra = 1; }
    else if ((c & 0xF0) == 0xE0) { cp = c & 0x0F; extra = 2; }
    else if ((c & 0xF8) == 0xF0) { cp = c & 0x07; extra = 3; }
    else { u.push_back(0xFFFD); ++i; continue; }
    bool ok = i + extra < s.size() + (extra ? 0 : 1);
    for (int k = 1; ok && k <= extra; ++k) {
      if (i + k >= s.size() || (((unsigned char)s[i + k]) & 0xC0) != 0x80) ok = false;
      else cp = (cp << 6) | (((unsigned char)s[i + k]) & 0x3F);
    }
    if (!ok) { u.push_back(0xFFFD); ++i; continue; }
    i += extra + 1;
    if (cp >= 0x10000) {
      cp -= 0x10000;
      u.push_back((char16_t)(0xD800 + (cp >> 10)));
      u.push_back((char16_t)(0xDC00 + (cp & 0x3FF)));
    } else {
      u.push_back((char16_t)cp);
    }
  }
  jstring r = env->NewString(reinterpret_cast<const jchar *>(u.data()), (jsize)u.size());
  if (!r) throw Pending{};
  return r;
}

class JavaSink : public folio::Callbacks {
 public:
  JavaSink(JNIEnv *env, jobject sink) : env_(env), sink_(sink) {
    jclass cls = env->GetObjectClass(sink);
    progress_ = env->GetMethodID(cls, "progress", "(IIF)Z");
    log_ = env->GetMethodID(cls, "log", "(Ljava/lang/String;)V");
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck() || !progress_ || !log_) throw Pending{};
  }
  bool progress(int page, int pages, double within) override {
    jboolean go = env_->CallBooleanMethod(sink_, progress_, page, pages, (jfloat)within);
    if (env_->ExceptionCheck()) throw Pending{};
    return go;
  }
  void log(const std::string &line) override {
    jstring s = jstr(env_, line);
    env_->CallVoidMethod(sink_, log_, s);
    env_->DeleteLocalRef(s);
    if (env_->ExceptionCheck()) throw Pending{};
  }

 private:
  JNIEnv *env_;
  jobject sink_;
  jmethodID progress_, log_;
};

void raise(JNIEnv *env, const char *cls, const std::string &msg) {
  if (env->ExceptionCheck()) return;
  jclass c = env->FindClass(cls);
  if (c) env->ThrowNew(c, msg.c_str());
}
}  // namespace

extern "C" JNIEXPORT jstring JNICALL Java_de_folio_djvupdf_Decoder_convert(JNIEnv *env, jclass, jstring input,
                                                                             jstring output, jstring title,
                                                                             jstring producer, jstring placeholder,
                                                                             jboolean text, jobject sink) {
  try {
    folio::Options o;
    o.input = utf(env, input);
    o.output = utf(env, output);
    o.title = utf(env, title);
    o.producer = utf(env, producer);
    o.placeholder = utf(env, placeholder);
    o.text = text;
    JavaSink cb(env, sink);
    folio::Result r = folio::convert(o, cb);
    std::string summary = "pages=" + std::to_string(r.pages) + ";text=" + std::to_string(r.textPages) +
                          ";words=" + std::to_string(r.words) + ";outline=" + std::to_string(r.outlineItems) +
                          ";bytes=" + std::to_string(r.bytes) + ";damaged=";
    for (size_t i = 0; i < r.damaged.size(); ++i) summary += (i ? "," : "") + std::to_string(r.damaged[i]);
    return jstr(env, summary);
  } catch (const Pending &) {
  } catch (const folio::Cancelled &) {
    raise(env, "java/io/InterruptedIOException", "cancelled");
  } catch (const std::bad_alloc &) {
    raise(env, "java/io/IOException", "out of memory");
  } catch (const std::exception &e) {
    raise(env, "java/io/IOException", e.what());
  } catch (...) {
    raise(env, "java/io/IOException", "DjVu decoder");
  }
  return nullptr;
}

extern "C" JNIEXPORT jobjectArray JNICALL Java_de_folio_djvupdf_Decoder_components(JNIEnv *env, jclass, jstring input,
                                                                                     jobject sink) {
  try {
    JavaSink cb(env, sink);
    std::vector<std::string> names = folio::components(utf(env, input), cb);
    jclass str = env->FindClass("java/lang/String");
    if (!str) throw Pending{};
    jobjectArray arr = env->NewObjectArray((jsize)names.size(), str, nullptr);
    if (!arr) throw Pending{};
    for (size_t i = 0; i < names.size(); ++i) {
      jstring s = jstr(env, names[i]);
      env->SetObjectArrayElement(arr, (jsize)i, s);
      env->DeleteLocalRef(s);
    }
    return arr;
  } catch (const Pending &) {
  } catch (const std::bad_alloc &) {
    raise(env, "java/io/IOException", "out of memory");
  } catch (const std::exception &e) {
    raise(env, "java/io/IOException", e.what());
  } catch (...) {
    raise(env, "java/io/IOException", "DjVu decoder");
  }
  return nullptr;
}
