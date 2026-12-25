package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HiddenSpider = card("Hidden Spider") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a creature spell with flying, if this permanent is an enchantment, it " +
        "becomes a 3/5 Spider creature with reach. (It can block creatures with flying.)"

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 3, toughness = 5,
            creatureTypes = setOf("Spider"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.REACH),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "264"
        artist = "Thomas M. Baxa"
        flavorText = "It wants only to dress you in silk."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab2640cb-7d0b-40e5-9624-02c64b2f9830.jpg?1783946313"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2008-05-01", "The ability only triggers if the creature spell has flying, regardless of whether an effect would cause the creature to have flying once it entered.")
        ruling("2008-04-01", "This card now uses the Reach keyword ability to enable the blocking of flying creatures. This works because a creature with flying can only be blocked by creatures with flying or reach.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
    }
}
