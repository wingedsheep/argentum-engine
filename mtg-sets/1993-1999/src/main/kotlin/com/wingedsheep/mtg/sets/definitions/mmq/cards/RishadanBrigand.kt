package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RishadanBrigand = card("Rishadan Brigand") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, each opponent sacrifices a permanent of their choice unless they pay " +
        "{3}.\n" +
        "This creature can block only creatures with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            // Every payment and choice in turn order, then all the sacrifices together.
            val chosen = collectFrom(Player.EachOpponent) {
                val unpaid = runCollecting({ declined ->
                    Effects.MayPay(
                        cost = Effects.PayMana("{3}"),
                        then = Effects.Nothing,
                        otherwise = declined,
                        descriptionOverride = "You may pay {3}. If you don't, sacrifice a permanent of your choice."
                    )
                }) { storePlayer() }
                val permanents = gather(
                    CardSource.ControlledPermanents(Player.You, GameObjectFilter.Permanent, forSacrifice = true)
                )
                chooseExactly(unpaid.count, permanents, prompt = "Choose a permanent to sacrifice", useTargetingUI = true)
            }
            sacrifice(chosen)
        }
    }

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Scott Hampton"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6efb653-97d8-4bc7-af8f-0b09fda655ff.jpg?1783945963"
    }
}
