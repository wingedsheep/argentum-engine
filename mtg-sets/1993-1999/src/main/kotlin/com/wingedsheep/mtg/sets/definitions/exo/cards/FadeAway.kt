package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FadeAway = card("Fade Away") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "For each creature, its controller sacrifices a permanent of their choice unless they pay {1}."

    spell {
        effect = Effects.Pipeline {
            // Every payment and choice in turn order, then all the sacrifices together.
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val unpaid = collectFrom(GroupFilter.AllCreaturesYouControl) {
                    runCollecting({ declined ->
                        Effects.MayPay(
                            cost = ManaCost.parse("{1}"),
                            then = Effects.Nothing,
                            otherwise = declined,
                            subject = EffectTarget.IterationEntity
                        )
                    }) { storeEntity() }
                }
                val permanents = gather(
                    CardSource.ControlledPermanents(Player.You, GameObjectFilter.Permanent, forSacrifice = true)
                )
                chooseExactly(unpaid.count, permanents, prompt = "Choose permanents to sacrifice", useTargetingUI = true)
            }
            sacrifice(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Jeff Miracola"
        flavorText = "\"Consider the fable of the greedy herder. As her flock grew, so did her weariness; she slept, and the sheep wandered off.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6f9103e-dcc2-4f7a-a8ca-eaa831f5f83b.jpg?1783946525"
        ruling("2004-10-04", "At the beginning of the resolution, each player counts up the number of creatures they control, then they make the required number of payments and/or sacrifices. The active player announces their choices first followed by the other players, but all the sacrifices are done at the same time. Because of this, you can’t sacrifice one creature in order to pay for another and thereby avoid payment for the first.")
        ruling("2004-10-04", "You can choose to pay some mana and sacrifice some permanents if you have more than one creature.")
        ruling("2004-10-04", "You can activate mana abilities during the resolution if you decide to pay mana.")
    }
}
