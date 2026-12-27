package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ShriekingGrotesque = card("Shrieking Grotesque") {
    manaCost = "{2}{W}"
    colorIdentity = "WB"
    typeLine = "Creature — Gargoyle"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, if {B} was spent to cast it, target player discards a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredBlack = 1)
        val player = target(Targets.Player)
        effect = Effects.Discard(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Dany Orizio"
        flavorText = "Orzhov mage-sculptors bring their stone to life before they carve it. The shrieking begins as soon as the mouths are formed."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c221f01-b094-41c7-bb5f-eef97cbf584e.jpg"
    }
}
