package io.kotest.provided

import com.wingedsheep.engine.support.HangGuardedProjectConfig
import com.wingedsheep.rules.coverage.SuiteCoverageTest
import com.wingedsheep.rules.coverage.Vocabulary
import io.kotest.core.listeners.AfterSpecListener
import io.kotest.core.spec.Spec
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** Installs the shared anti-hang guard, and checks after a full run that nothing in the SDK went unused. */
class ProjectConfig : HangGuardedProjectConfig() {
    private val ran: MutableSet<Class<*>> = ConcurrentHashMap.newKeySet()

    override val extensions = super.extensions + object : AfterSpecListener {
        override suspend fun afterSpec(spec: Spec) {
            ran += spec.javaClass
        }
    }

    override suspend fun afterProject() {
        if (!ran.containsAll(SuiteCoverageTest.specClasses())) return // a filtered run proves nothing
        val unused = Vocabulary.unused
        File("build/reports/unused-vocabulary.txt").apply { parentFile.mkdirs() }.writeText(unused.joinToString("\n"))
        check(unused.isEmpty()) {
            "${unused.size} SDK building blocks are used by no test in this suite. Add a rule for each:\n" +
                unused.joinToString("\n") { "  $it" }
        }
    }
}
