package io.kotest.provided

import com.wingedsheep.engine.support.HangGuardedProjectConfig
import com.wingedsheep.rules.coverage.Removal
import com.wingedsheep.rules.coverage.SuiteCoverageTest
import com.wingedsheep.rules.coverage.Vocabulary
import io.kotest.core.listeners.AfterSpecListener
import io.kotest.core.spec.Spec
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** Installs the shared anti-hang guard, and checks after a full run what only the whole suite can show. */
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
        check(Removal.neverStops.isEmpty()) {
            "No rule notices when these are taken away. Either the engine ignores that, or a rule is missing:\n" +
                Removal.neverStops.joinToString("\n") { "  $it" }
        }
    }
}
