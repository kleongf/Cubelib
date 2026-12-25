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
version = "1.0.0-beta.3" // TODO: change this

dependencies {
    // Teams bring their own SDK. This is the oldest version the library is compiled against.
    val sdk = listOf("RobotCore", "Hardware").map { "org.firstinspires.ftc:$it:11.0.0" }
    sdk.forEach { compileOnly(it) }
    sdk.forEach { testImplementation(it) }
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

    content {
        // Sources and javadoc jars come from AGP's publishing block above.
        androidComponents("release")
    }

    // Publishes to ~/.m2 with no signing and no secrets, so a team can try the library first.
    localSpec()

    centralPortalSpec {
        signing {
            key = secret("MVN_GPG_KEY")
            password = secret("MVN_GPG_PASSWORD")
        }
        auth {
            user = secret("SONATYPE_USERNAME")
            password = secret("SONATYPE_PASSWORD")
        }
        allowMavenCentralSync = true
    }
}

