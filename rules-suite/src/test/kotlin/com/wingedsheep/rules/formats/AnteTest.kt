package com.wingedsheep.rules.formats

import com.wingedsheep.engine.core.GameConfig
import com.wingedsheep.engine.core.GameInitializer
import com.wingedsheep.engine.core.PlayerConfig
import com.wingedsheep.engine.mechanics.ante.AnteSettlement
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/** Playing for keeps. */
class AnteTest : RulesTest({

    /** Each player antes the top card of their library, in a game played for ante or not. */
    fun Game.anted(forAnte: Boolean = true): List<Obj> {
        driver.replaceState(state.copy(playingForAnte = forAnte))
        val cards = seats.map { it.hasOnTopOfLibrary(creature(1, 1)) }
        you.does(Effects.ForEachPlayer(Player.Each, Patterns.Library.anteTop()))
        cards.map { it.zone } shouldBe seats.map { Zone.ANTE }
        return cards
    }

    /** The cards that change hands for good, and who gets them. */
    fun Game.settled() = AnteSettlement.settle(state).associate { it.cardId to it.toPlayerId }

    fun Game.loses(seat: Seat) = seat.does(Effects.SetLifeTotal(0))

    section("Playing for ante") {
        rule("407.2", "each player antes one card before drawing their opening hand") {
            val registry = CardRegistry().apply { register(land(name = "Plot")) }
            for (forAnte in listOf(true, false)) {
                val start = GameInitializer(registry).initializeGame(
                    GameConfig(List(2) { PlayerConfig("Player $it", Deck.of("Plot" to 20)) }, skipMulligans = true, playingForAnte = forAnte)
                )
                val anted = if (forAnte) 1 else 0
                for (player in start.playerIds)
                    listOf(Zone.ANTE, Zone.HAND, Zone.LIBRARY).map { start.state.getZone(ZoneKey(player, it)).size } shouldBe listOf(anted, 7, 13 - anted)
            }
        }
        rule("407.2", "the winner becomes the owner of everything in the ante, once the game is over") {
            val (_, theirs) = anted()
            settled() shouldBe emptyMap()
            loses(opponent)
            settled() shouldBe mapOf(theirs.id to you.id)
        }
        rule("407.2", "nobody takes anything after a draw") {
            anted()
            you.does(Effects.ForEachPlayer(Player.Each, Effects.SetLifeTotal(0)))
            settled() shouldBe emptyMap()
        }
        rule("407.1", "nobody takes anything in a game not played for ante") {
            anted(forAnte = false)
            loses(opponent)
            settled() shouldBe emptyMap()
        }
        rule("407.3", "a card that changed owners is kept, unless the winner takes it back out of the ante") {
            val (mine, theirs) = anted()
            you.does(Effects.ChangeOwnership(EffectTarget.SpecificEntity(theirs.id)))
            opponent.does(Effects.ChangeOwnership(EffectTarget.SpecificEntity(mine.id)))
            settled() shouldBe mapOf(theirs.id to you.id, mine.id to opponent.id)
            loses(opponent)
            settled() shouldBe mapOf(theirs.id to you.id)
        }
    }
})
