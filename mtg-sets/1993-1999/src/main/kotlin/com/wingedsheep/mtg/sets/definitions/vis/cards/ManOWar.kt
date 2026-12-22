package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Man-o'-War
 * {2}{U}
 * Creature — Jellyfish
 * 2/2
 * When this creature enters, return target creature to its owner's hand.
 */
val ManOWar = card("Man-o'-War") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Jellyfish"
    oracleText = "When this creature enters, return target creature to its owner's hand."
    power = 2
    toughness = 2
    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.Move(t, Zone.HAND)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Jon J Muth"
        flavorText = "\"Beauty to the eye does not always translate to the touch.\"\n—Naimah, Femeref philosopher"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dbf9bf9-75cd-4b25-a3a1-43b7e029700b.jpg"
        ruling("2019-06-14", "If there are no other creatures on the battlefield when Man-o'-War enters the battlefield, its ability must target itself.")
    }
}
