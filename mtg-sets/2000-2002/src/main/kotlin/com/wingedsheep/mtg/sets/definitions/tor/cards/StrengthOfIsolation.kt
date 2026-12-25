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
 * Strength of Isolation — Torment #17
 * {1}{W} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +1/+2 and has protection from black.
 * Madness {W}
 *
 * The protection spares no Aura: black Auras on the creature are put into the graveyard, and so
 * would this one be if it became black (CR 702.16c).
 */
val StrengthOfIsolation = card("Strength of Isolation") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+2 and has protection from black.\n" +
        "Madness {W} (If you discard this card, discard it into exile. When you do, cast it for " +
        "its madness cost or put it into your graveyard.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 2)
    }

    staticAbility {
        ability = GrantProtection(Color.BLACK)
    }

    madness("{W}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/7676e6fb-030d-40aa-a914-27ab6d7d5fc5.jpg?1783945168"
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
