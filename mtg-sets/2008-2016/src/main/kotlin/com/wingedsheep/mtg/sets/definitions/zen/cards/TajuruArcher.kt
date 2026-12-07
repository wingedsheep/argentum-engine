package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Tajuru Archer
 * {2}{G}
 * Creature — Elf Archer Ally
 * 1/2
 * Whenever this creature or another Ally you control enters, you may have this creature deal damage to target creature with flying equal to the number of Allies you control.
 *
 * Murasa Pyromancer's rally trigger with the target narrowed to creatures with flying. The
 * damage source defaults to the ability's source — this creature. The Ally count is taken on
 * resolution.
 */
val TajuruArcher = card("Tajuru Archer") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer Ally"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature or another Ally you control enters, you may have this creature deal damage to target creature with flying equal to the number of Allies you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
            flier,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "185"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec46dbeb-f9b3-4e0f-a61f-52a91da6f087.jpg"
    }
}
