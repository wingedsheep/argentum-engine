package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SteelLeafPaladin = card("Steel Leaf Paladin") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Elf Knight"
    power = 4
    toughness = 4
    oracleText = "First strike\n" +
        "When this creature enters, return a green or white creature you control to its owner's hand."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a green or white creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28e8697f-fdf3-4a1a-a84d-dd29b17336c2.jpg?1783945602"
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
