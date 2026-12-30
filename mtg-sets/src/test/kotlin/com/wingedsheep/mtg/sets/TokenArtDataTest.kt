package com.wingedsheep.mtg.sets

import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.mtg.sets.tokens.collectGaps
import com.wingedsheep.sdk.core.Color
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files

class TokenArtDataTest : FunSpec({
    test("a companion can borrow just the requested tokens and keeps its own printings") {
        // C21 prints Food. Treasure is missing, and unrequested MKC tokens must stay out.
        val borrowed = TokenArtData.borrowedFrom("MKC", "C21", "Treasure", "Food")
        borrowed.map { it.name } shouldBe listOf("Treasure")
        borrowed.single().imageUri shouldBe TokenArtData.forSet("MKC").single { it.name == "Treasure" }.imageUri
    }

    test("Dark Ascension borrows Innistrad's green Wolf without its black Wolf") {
        val set = MtgSetCatalog.all.single { it.code == "DKA" }
        val wolf = TokenArtData.forSet(set).single { it.name == "Wolf" }
        wolf.colors shouldBe setOf(Color.GREEN)
        wolf.power shouldBe 2
        wolf.toughness shouldBe 2
    }

    test("every local token illustration ships with the web client") {
        val public = SetSourceRoots.repoRoot.resolve("web-client/public")
        MtgSetCatalog.all.flatMap { TokenArtData.forSet(it) }
            .map { it.imageUri }
            .distinct()
            .filter { it.startsWith("/") }
            .filterNot { Files.isRegularFile(public.resolve(it.removePrefix("/"))) }
            .shouldBeEmpty()
    }

    test("every statically identified token has set-scoped art") {
        collectGaps().map { "[${it.setCode}] ${it.describe()}" }.shouldBeEmpty()
    }
})
