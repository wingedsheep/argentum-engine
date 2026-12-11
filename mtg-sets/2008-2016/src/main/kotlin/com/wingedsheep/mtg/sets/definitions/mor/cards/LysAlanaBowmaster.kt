package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Lys Alana Bowmaster
 * {2}{G}
 * Creature — Elf Archer
 * 2/2
 * Reach
 * Whenever you cast an Elf spell, you may have this creature deal 2 damage to target creature with flying.
 *
 * The trigger reads the *spell's* subtype, so Kindred Elf spells feed it alongside Elf creature spells.
 */
val LysAlanaBowmaster = card("Lys Alana Bowmaster") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer"
    power = 2
    toughness = 2
    oracleText = "Reach\nWhenever you cast an Elf spell, you may have this creature deal 2 damage to target creature with flying."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype(Subtype.ELF))
        optional = true
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(2, flier)
        description = "you may have this creature deal 2 damage to target creature with flying."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fac845bd-becd-4c58-9561-7cdf2adca058.jpg?1783942778"
        ruling("2020-11-10", "An ability that triggers when a player casts a spell resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
