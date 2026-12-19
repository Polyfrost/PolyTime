plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    fabricApi = false
    oneconfig()
}

interface Injected {
    @get:Inject val archives: ArchiveOperations
}

val bundleOnly: Configuration = configurations.create("bundleOnly")
configurations.implementation { extendsFrom(bundleOnly) }

dependencies {
    bundleOnly("org.shredzone.commons:commons-suncalc:${polyfrost.prop("deps.suncalc")}")
}

tasks.jar {
    val archives = objects.newInstance<Injected>().archives
    from(bundleOnly.elements.map { jars -> jars.map { archives.zipTree(it) } }) {
        // a module descriptor at the jar root would turn the mod jar into that module
        exclude("module-info.class")
    }
}
