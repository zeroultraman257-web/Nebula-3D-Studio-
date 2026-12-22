#include <jni.h>
#include "mesh.hpp"
extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_nebula3d_studio_NativeMesh_cube(JNIEnv* e, jobject) {
    auto t = Mesh::cube().triangles();
    auto a = e->NewFloatArray((jsize)t.size());
    e->SetFloatArrayRegion(a, 0, (jsize)t.size(), t.data());
    return a;
}
