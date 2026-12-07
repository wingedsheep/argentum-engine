package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Undead Slayer
 * {2}{W}
 * Creature — Human Cleric
 * 2/2
 * {W}, {T}: Exile target Skeleton, Vampire, or Zombie.
 *
 * The target names creature types and no card type, so it is any permanent with one of them
 * (a Kindred permanent qualifies too) — a [GameObjectFilter.Permanent] with a `withAnySubtype` union.
 */
val UndeadSlayer = card("Undead Slayer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "{W}, {T}: Exile target Skeleton, Vampire, or Zombie."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(
            TargetFilter(GameObjectFilter.Permanent.withAnySubtype("Skeleton", "Vampire", "Zombie")),
        )
        effect = Effects.Exile(t)
        description = "{W}, {T}: Exile target Skeleton, Vampire, or Zombie."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Eric Fortune"
        flavorText = "\"My motive is not vengeance but mercy. I deliver the soulless back to their severed souls.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3439568c-606e-4b95-b4fc-4d31e12ff30a.jpg?1783942397"
        ruling(
            "2009-10-01",
            "Undead Slayer's ability must target a permanent (not a card in the graveyard) with at least one of " +
                "the listed creature types."
        )
    }
}
