package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VeilOfBirds = card("Veil of Birds") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a spell, if this permanent is an enchantment, it becomes a 1/1 Bird " +
        "creature with flying."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 1, toughness = 1,
            creatureTypes = setOf("Bird"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.FLYING),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Heather Hudson"
        flavorText = "When wind marries sky, even the bride's veil sings her praises."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55bd3fac-44b6-4078-a096-8d47b01ea979.jpg?1783946352"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
