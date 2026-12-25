package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyDamageAmount

val SulfuricVapors = card("Sulfuric Vapors") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "If a red spell would deal damage to a permanent or player, it deals that much damage plus 1 to " +
        "that permanent or player instead."

    replacementEffect(ModifyDamageAmount(
        modifier = 1,
        appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.Any.currentlyIn(Zone.STACK).withColor(Color.RED))
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "220"
        artist = "Lawrence Snelly"
        flavorText = "It was the dragons who first learned to chase their prey into the vapors before igniting them."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e133997f-1620-4fe9-8275-057edc998fba.jpg?1783946323"
        ruling("2004-10-04", "The ability is a replacement effect which is applied when damage would become dealt.")
        ruling("2004-10-04", "If the red spell damages more than one target, add 1 to each target.")
    }
}
