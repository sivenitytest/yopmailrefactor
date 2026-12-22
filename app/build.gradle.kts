plugins {
    kotlin("jvm") version "2.1.10"
}

dependencies {
    testImplementation("io.appium:java-client:9.3.0")
    testImplementation("org.testng:testng:7.10.2")
    testImplementation("org.slf4j:slf4j-simple:2.0.17")
    testImplementation("io.qameta.allure:allure-testng:2.25.0")
    testImplementation("com.browserstack:browserstack-java-sdk:1.24.1")
}

tasks.test {
    // Appium/UI tests are not cacheable by source fingerprints — always execute.
    outputs.upToDateWhen { false }

    // Harness exports USE_BROWSERSTACK / BROWSERSTACK_* in the shell — forward into the test JVM.
    System.getenv().forEach { (key, value) ->
        if (key == "USE_BROWSERSTACK" || key.startsWith("BROWSERSTACK_")) {
            environment(key, value)
        }
    }

    useTestNG {
        val suite = project.findProperty("suite") as String?
        if (suite != null) {
            suites(suite)
        }
        val groups = project.findProperty("groups") as String?
        if (groups != null) {
            includeGroups(*groups.split(",").toTypedArray())
        }
    }

    // Quieter Appium/Selenium/BrowserStack logs; use -Dtest.verbose=true for framework println.
    systemProperty("org.slf4j.simpleLogger.defaultLogLevel", "warn")
    val verboseFramework = project.findProperty("test.verbose") as String? ?: "false"
    systemProperty("test.verbose", verboseFramework)

    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

kotlin {
    jvmToolchain(21)
}