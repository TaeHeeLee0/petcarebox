// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // google-services.json 파일 입력 후 주석 해제.
    id("com.google.gms.google-services") version "4.4.4" apply false
}