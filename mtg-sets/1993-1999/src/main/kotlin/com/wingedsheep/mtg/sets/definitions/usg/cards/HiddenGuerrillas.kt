package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HiddenGuerrillas = card("Hidden Guerrillas") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts an artifact spell, if this permanent is an enchantment, it becomes a 5/3 " +
        "Soldier creature with trample."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Artifact)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 5, toughness = 3,
            creatureTypes = setOf("Soldier"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.TRAMPLE),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "261"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ab16fbb-1542-4ba6-9a06-30806176572c.jpg?1783946315"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
    }
}
