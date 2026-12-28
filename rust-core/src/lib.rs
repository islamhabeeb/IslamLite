mod url_filter;

use jni::objects::{JClass, JString};
use jni::sys::jboolean;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn
Java_com_islamlite_browser_RustBridge_nativeShouldBlock(
    mut env: JNIEnv,
    _class: JClass,
    input: JString,
) -> jboolean {
    let url: String = match env.get_string(&input) {
        Ok(value) => value.into(),
        Err(_) => return 0,
    };
    if url_filter::should_block(&url) { 1 } else { 0 }
}
