package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeizeTheSpotlight = card("Seize the Spotlight") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each opponent chooses fame or fortune. For each player who chose fame, gain control of a creature " +
        "that player controls until end of turn. Untap those creatures and they gain haste until end of " +
        "turn. For each player who chose fortune, you draw a card and create a Treasure token."

    spell {
        effect = Effects.Pipeline {
            val fame = collectFrom(Player.EachOpponent) {
                runCollecting(wrap = { Effects.May(
                    effect = it,
                    prompt = "Choose fame? If you decline, you choose fortune."
                ) }) { storePlayer() }
            }
            val fortune = storeNumber(DynamicAmounts.playerCount(Player.EachOpponent) - fame.count)
            forEachPlayer(fame.asPlayers) {
                val pool = gather(GameObjectFilter.Creature.youControl())
                val chosen = chooseExactly(1, pool, chooser = Chooser.SourceController,
                    prompt = "Choose a creature to gain control of", useTargetingUI = true)
                ifNotEmpty(chosen) {
                    run(Effects.GiveControl(chosen.asTarget, EffectTarget.PlayerRef(Player.ControllerOfSource), Duration.EndOfTurn))
                    run(Effects.Untap(chosen.asTarget))
                    run(Effects.GrantKeyword(Keyword.HASTE, chosen.asTarget))
                }
            }
            run(Effects.DrawCards(fortune.amount))
            run(Effects.CreateTreasure(fortune.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b4df2f7-8d17-4484-85a3-b8f3e4dd0c7c.jpg?1783923359"
    }
}
