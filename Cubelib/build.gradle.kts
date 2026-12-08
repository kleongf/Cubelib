plugins {
    id("com.android.library")
    id("io.deepmedia.tools.deployer") version "0.18.0"
}

android {
    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }

    namespace = "io.github.kleongf.cubelib" // TODO: change this
    compileSdk = 30

    defaultConfig {
        minSdk = 24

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
}

group = "io.github.kleongf" // TODO: change this
version = "1.0.0-beta.2" // TODO: change this

dependencies {
    testImplementation("junit:junit:4.13.2")
}

deployer {
    projectInfo {
        name = "Cubelib" // TODO: change this
        description = "Software library created by team 23641 Cuberobot" // TODO: change this
        url = "https://github.com/kleongf/cubelib" // TODO: change this
        scm {
            fromGithub("kleongf", "Cubelib") // TODO: change this
        }
        license(MIT)
        developer("Kevin Fong", "gevikfonn@gmail.com") // TODO: change this
    }

    signing {
        key = secret("MVN_GPG_KEY")
        password = secret("MVN_GPG_PASSWORD")
    }

    content {
        // Sources and javadoc jars come from AGP's publishing block above.
        androidComponents("release")
    }

    centralPortalSpec {
        auth {
            user = secret("SONATYPE_USERNAME")
            password = secret("SONATYPE_PASSWORD")
        }
        allowMavenCentralSync = false
    }
}

