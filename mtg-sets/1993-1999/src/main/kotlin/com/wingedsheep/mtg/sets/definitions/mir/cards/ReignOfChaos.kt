package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ReignOfChaos = card("Reign of Chaos") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy target Plains and target white creature.\n" +
        "• Destroy target Island and target blue creature."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target Plains and target white creature") {
                target(TargetFilter.Land.withSubtype(Subtype.PLAINS))
                target(TargetFilter.Creature.withColor(Color.WHITE))
                effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
            }
            mode("Destroy target Island and target blue creature") {
                target(TargetFilter.Land.withSubtype(Subtype.ISLAND))
                target(TargetFilter.Creature.withColor(Color.BLUE))
                effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "190"
        artist = "Kathryn Rathke"
        flavorText = "\"The Burning Isles are the home to a dozen lords who claim dominion. Jamuraa will look to only one leader: me.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9285b14a-fc8e-457a-b803-202e05be41e5.jpg?1783947074"
    }
}
