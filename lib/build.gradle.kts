plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("maven-publish")
    id("signing")
}

android {
    namespace = "io.github.rumururu.dfhanalytics"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    testImplementation("junit:junit:4.13.2")
}

// Maven Central Publishing
val groupId = "io.github.rumururu"
val artifactId = "devfeedbackhub-analytics"
val versionName = "1.0.0"

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                this.groupId = groupId
                this.artifactId = artifactId
                this.version = versionName

                pom {
                    name.set("DevFeedbackHub Analytics SDK")
                    description.set("Lightweight analytics SDK for DevFeedbackHub - track tester behavior in Android apps")
                    url.set("https://github.com/rumururu/devfeedbackhub-analytics-android")

                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }

                    developers {
                        developer {
                            id.set("rumururu")
                            name.set("mkideabox")
                            email.set("mkideabox@gmail.com")
                        }
                    }

                    scm {
                        connection.set("scm:git:git://github.com/rumururu/devfeedbackhub-analytics-android.git")
                        developerConnection.set("scm:git:ssh://github.com:rumururu/devfeedbackhub-analytics-android.git")
                        url.set("https://github.com/rumururu/devfeedbackhub-analytics-android")
                    }
                }
            }
        }

        repositories {
            maven {
                name = "MavenCentral"
                url = uri("https://central.sonatype.com/api/v1/publisher/deployments/download/")
                credentials {
                    username = findProperty("ossrhUsername") as String? ?: ""
                    password = findProperty("ossrhPassword") as String? ?: ""
                }
            }
        }
    }

    signing {
        sign(publishing.publications["release"])
    }
}
