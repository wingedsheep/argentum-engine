package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaExpiry

val SakuraTribeSpringcaller = card("Sakura-Tribe Springcaller") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake Shaman"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, add {G}. Until end of turn, you don't lose this mana as steps and phases end."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddMana(Color.GREEN, 1, expiry = ManaExpiry.KEPT_UNTIL_END_OF_TURN)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2ca7687-ba90-4479-8c6e-ece3f29fff12.jpg?1783944180"
    }
}
