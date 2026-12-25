package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GlavaFiveAdventsMage = card("Glava, Five-Advents Mage") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Wizard"
    power = 5
    toughness = 5
    oracleText = "Whenever you cast a permanent spell with {X} in its mana cost or activate an ability with {X} in " +
        "its activation cost that isn't a mana ability, you may have the value of X become 5. Do this only " +
        "once each turn."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.casts(GameObjectFilter.Permanent.hasXInManaCost()),
            Triggers.you.activatesAbility(excludeManaAbilities = true, requireXInCost = true)
        )
        optional = true
        effectOncePerTurn = true
        effect = Effects.SetSpellX(5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Zack Stella"
        flavorText = "\"The Third Advent brings hunger. Feed it, but never sate it. Hunger begets growth.\"\n—*Path of the Pentarch*"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8862e68-432f-4374-bd33-474d7349a0bf.jpg?1792739960"
    }
}
