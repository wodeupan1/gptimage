#include <jni.h>
extern "C" JNIEXPORT jstring JNICALL Java_com_gintokix_gptimage_MainActivity_nativeAbi(JNIEnv* env,jobject){return env->NewStringUTF("arm64-v8a");}
