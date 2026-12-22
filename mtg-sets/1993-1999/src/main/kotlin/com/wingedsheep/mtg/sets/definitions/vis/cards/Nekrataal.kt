package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Nekrataal
 * {2}{B}{B}
 * Creature — Human Assassin
 * 2/1
 * First strike
 * When this creature enters, destroy target nonartifact, nonblack creature. That creature can't be regenerated.
 */
val Nekrataal = card("Nekrataal") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    oracleText = "First strike\nWhen this creature enters, destroy target nonartifact, nonblack creature. That creature can't be regenerated."
    power = 2
    toughness = 1
    keywords(Keyword.FIRST_STRIKE)
    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature.nonartifact().notColor(Color.BLACK))
        effect = Effects.Destroy(t, noRegenerate = true)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Adrian Smith"
        flavorText = "\"I have seen the horrors Kaervek has freed. My betrayal is certain—but of Kaervek or of Jamuraa, I cannot say.\"\n—Jolrael"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dba3e342-88b7-4692-a3f7-a3f56c0cf6b5.jpg"
        ruling("2016-06-08", "Nothing happens if there are no nonartifact, nonblack creatures on the battlefield when Nekrataal enters the battlefield, but if there is one, you must target it, even if it’s a creature you control.")
    }
}
