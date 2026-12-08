package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Esperzoa
 * {2}{U}
 * Artifact Creature — Jellyfish
 * 4/3
 * Flying
 * At the beginning of your upkeep, return an artifact you control to its owner's hand.
 *
 * The bounce doesn't target: the artifact is chosen as the trigger resolves (Gather → Select →
 * Move), and Esperzoa itself is a legal choice — the only one if you control no other artifact.
 */
val Esperzoa = card("Esperzoa") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Jellyfish"
    oracleText = "Flying\nAt the beginning of your upkeep, return an artifact you control to its owner's hand."
    power = 4
    toughness = 3

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        description = "At the beginning of your upkeep, return an artifact you control to its owner's hand."
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Artifact,
                    player = Player.You,
                )
            )
            val returned = chooseExactly(
                1,
                from = candidates,
                prompt = "Return an artifact you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Warren Mahy"
        flavorText = "The more metal it digests, the more its jelly will fetch on the alchemists' market."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def637cb-40b2-4715-9b43-872c8f9aaabe.jpg?1783942489"
        ruling("2020-08-07", "When Esperzoa's ability resolves, if you control no other artifacts, you'll have to return Esperzoa itself.")
    }
}
