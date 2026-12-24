package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val RoadOfReturn = card("Road of Return") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Return target permanent card from your graveyard to your hand.\n" +
        "• Put your commander into your hand from the command zone.\n" +
        "Entwine {2} (Choose both if you pay the entwine cost.)"

    entwine("{2}")

    spell {
        entwineModal {
            mode("Return target permanent card from your graveyard to your hand") {
                val card = target(TargetFilter.PermanentInYourGraveyard)
                effect = Effects.Move(card, Zone.HAND)
            }
            mode("Put your commander into your hand from the command zone") {
                effect = Effects.Pipeline {
                    val commanders = gather(CardSource.FromZone(Zone.COMMAND, Player.You, GameObjectFilter.Any.commander()))
                    toHand(chooseExactly(1, commanders, prompt = "Choose your commander to put into your hand"))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e718b21b-46d1-4844-985c-52745657b1ac.jpg?1783932803"
        ruling("2019-08-23", "The “commander tax” increases based on how many times a commander was cast from the command zone. Casting a commander from your hand doesn’t require that additional cost, and it doesn’t increase what the cost will be the next time you cast that commander from the command zone.")
        ruling("2019-08-23", "Certain cards in other sets with the partner keyword may allow you to have more than one commander. If you have two commanders in the command zone, Road of Return’s second mode puts one of your choice into your hand, not both.")
        ruling("2019-08-23", "If your commander isn’t in the command zone (or if you’re not playing the Commander variant), Road of Return’s second mode does nothing.")
    }
}
