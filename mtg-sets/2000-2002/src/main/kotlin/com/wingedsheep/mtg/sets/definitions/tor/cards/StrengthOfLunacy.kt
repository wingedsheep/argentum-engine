package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Strength of Lunacy — Torment #86
 * {1}{B} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+1 and has protection from white.
 * Madness {B}
 *
 * The protection spares no Aura: white Auras on the creature are put into the graveyard, and so
 * would this one be if it became white (CR 702.16c).
 */
val StrengthOfLunacy = card("Strength of Lunacy") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+1 and has protection from white.\n" +
        "Madness {B} (If you discard this card, discard it into exile. When you do, cast it for " +
        "its madness cost or put it into your graveyard.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 1)
    }

    staticAbility {
        ability = GrantProtection(Color.WHITE)
    }

    madness("{B}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "86"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afda26e7-4fdd-45e1-bcd1-f0abf91979aa.jpg?1783945151"
        ruling(
            "2022-12-08",
            "Casting a spell with madness ignores the timing rules based on the card's card type. For " +
                "example, you can cast a sorcery with madness if you discard it during an opponent's turn."
        )
        ruling(
            "2022-12-08",
            "If you choose not to cast a card with madness when the madness triggered ability resolves, " +
                "it's put into your graveyard. Madness doesn't give you another chance to cast it later."
        )
    }
}
