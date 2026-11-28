use jni::objects::{JClass, JString};
use jni::sys::{jint, jstring};
use jni::JNIEnv;
use std::sync::atomic::{AtomicUsize, Ordering};

static BLOCK_COUNT: AtomicUsize = AtomicUsize::new(0);

#[no_mangle]
pub extern "system" fn Java_com_swel_swiftlauncher_MainActivity_nativeVersion(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let output = env.new_string("Swift Rust Voxel 0.1.0").expect("JNI string");
    output.into_raw()
}

#[no_mangle]
pub extern "system" fn Java_com_swel_swiftlauncher_MainActivity_nativeBlockCount(
    _env: JNIEnv,
    _class: JClass,
) -> jint {
    BLOCK_COUNT.load(Ordering::Relaxed) as jint
}

#[no_mangle]
pub extern "system" fn Java_com_swel_swiftlauncher_MainActivity_nativePlaceBlock(
    _env: JNIEnv,
    _class: JClass,
    _x: jint,
    _y: jint,
    _z: jint,
    _block: jint,
) -> jint {
    BLOCK_COUNT.fetch_add(1, Ordering::Relaxed);
    1
}
