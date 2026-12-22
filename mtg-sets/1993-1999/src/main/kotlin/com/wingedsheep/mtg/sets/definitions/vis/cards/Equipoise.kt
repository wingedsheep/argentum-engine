package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Equipoise = card("Equipoise") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, for each land target player controls in excess of the number you " +
        "control, choose a land that player controls, then the chosen permanents phase out. Repeat this " +
        "process for artifacts and creatures. (While they're phased out, they're treated as though they " +
        "don't exist. They phase in before that player untaps during their next untap step.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        target(Targets.Player)
        effect = Effects.Pipeline {
            // Recount each type after the preceding group has phased out.
            for (filter in listOf(GameObjectFilter.Land, GameObjectFilter.Artifact, GameObjectFilter.Creature)) {
                val options = gather(CardSource.BattlefieldMatching(filter, player = Player.TargetPlayer))
                val excess = DynamicAmounts.nonNegative(
                    DynamicAmounts.battlefield(Player.TargetPlayer, filter).count() -
                        DynamicAmounts.battlefield(Player.You, filter).count()
                )
                val chosen = chooseExactly(excess, from = options, prompt = "Choose ${filter.description} to phase out")
                run(Effects.PhaseOutCollection(chosen))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53783312-3551-4361-ab02-c9651ce2a926.jpg?1783947008"
        ruling("2009-10-01", "You perform the selection and phasing out on lands first, then on artifacts, then on creatures. This means that if you choose an artifact creature during the second pass, your opponent will control one fewer creature when it comes time to perform the third pass.")
        ruling("2004-10-04", "In multiplayer games, you can choose a different target player each turn. You can even choose yourself.")
    }
}
