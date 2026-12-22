package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Opal Guardian — Time Spiral #30
 * {W}{W}{W} · Enchantment · Rare
 *
 * When an opponent casts a creature spell, if this permanent is an enchantment, this enchantment
 * becomes a 3/4 Gargoyle creature with flying and protection from red.
 *
 * "Becomes a … creature" with no "in addition to its other types" replaces its card types, so every
 * other permanent type is removed, as Majestic Metamorphosis does. It keeps its color and this
 * ability, and the change doesn't wear off. "If this permanent is an enchantment" is an
 * intervening-if: once it is only a creature, later triggers don't happen and ones already on the
 * stack do nothing.
 */
val OpalGuardian = card("Opal Guardian") {
    manaCost = "{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a creature spell, if this permanent is an enchantment, this enchantment becomes a 3/4 Gargoyle creature with flying and protection from red."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 3,
            toughness = 4,
            keywords = setOf(Keyword.FLYING),
            creatureTypes = setOf("Gargoyle"),
            removeTypes = setOf(
                CardType.ENCHANTMENT.name,
                CardType.ARTIFACT.name,
                CardType.LAND.name,
                CardType.PLANESWALKER.name,
                CardType.BATTLE.name,
                CardType.KINDRED.name,
            ),
            duration = Duration.Permanent,
        ) then Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self, Duration.Permanent)
        description = "When an opponent casts a creature spell, if this permanent is an enchantment, this enchantment becomes a 3/4 Gargoyle creature with flying and protection from red."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Christopher Rush"
        flavorText = "It was a moment in time, cast in stone—a moment whose time had come again."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/905ad286-e70b-46cd-87fd-eec13ed2d43b.jpg?1783943252"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2006-09-25", "Guardian's effect doesn't wear off.")
        ruling("2006-09-25", "After the triggered ability resolves, Opal Guardian is no longer an enchantment.")
        ruling("2006-09-25", "A face-down creature spell will cause Opal Guardian's ability to trigger (if it's an enchantment).")
    }
}
