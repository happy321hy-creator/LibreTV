#include <jni.h>
#include <node.h>
#include <vector>
#include <string>
#include <cstdlib>
#include <unistd.h>
extern "C" JNIEXPORT jint JNICALL Java_org_libretv_localtv_MainActivity_startNode(JNIEnv* env,jclass,jstring root,jstring password) {
 const char* r=env->GetStringUTFChars(root,nullptr);
 const char* p=env->GetStringUTFChars(password,nullptr);
 std::string dir(r), secret(p);
 env->ReleaseStringUTFChars(root,r); env->ReleaseStringUTFChars(password,p);
 if(chdir(dir.c_str())!=0) return -1;
 setenv("PASSWORD",secret.c_str(),1); setenv("HOSTNAME","127.0.0.1",1);
 setenv("PORT","18080",1); setenv("NODE_ENV","production",1);
 setenv("NEXT_TELEMETRY_DISABLED","1",1); setenv("HOME",dir.c_str(),1);
 std::vector<std::string> args={"node",dir+"/server.js"};
 std::vector<char> storage; for(auto& a:args){storage.insert(storage.end(),a.begin(),a.end());storage.push_back(0);}
 char* argv[]={storage.data(),storage.data()+5,nullptr};
 return node::Start(2,argv);
}
