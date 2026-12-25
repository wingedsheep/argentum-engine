package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VeiledSerpent = card("Veiled Serpent") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a spell, if this permanent is an enchantment, it becomes a 4/4 Serpent " +
        "creature with \"This creature can't attack unless defending player controls an Island.\"\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 4, toughness = 4,
            creatureTypes = setOf("Serpent"),
            removeTypes = setOf("ENCHANTMENT"),
            duration = Duration.Permanent
        ) then Effects.GrantStaticAbility(
            CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island")),
            EffectTarget.Self, Duration.Permanent
        )
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Bob Eggleton"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25193fd6-3156-48ff-90fa-71328ee7adf5.jpg?1783946352"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
