package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Korlash, Heir to Blackblade — Future Sight #87
 * {2}{B}{B} · Legendary Creature — Zombie Warrior · * / *
 *
 * Korlash's power and toughness are each equal to the number of Swamps you control.
 * {1}{B}: Regenerate Korlash.
 * Grandeur — Discard another card named Korlash, Heir to Blackblade: Search your library for up
 * to two Swamp cards, put them onto the battlefield tapped, then shuffle.
 *
 * The P/T is a characteristic-defining ability counting Swamps (by subtype, so nonbasic Swamps
 * count too) you control. Grandeur is an ability word; the discard draws from hand, so the Korlash
 * on the battlefield is never a candidate and "another" holds automatically (same shape as Oriss,
 * Samite Guardian). "Swamp cards" matches any card with the Swamp subtype, not just basics.
 */
val KorlashHeirToBlackblade = card("Korlash, Heir to Blackblade") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Zombie Warrior"
    oracleText = "Korlash's power and toughness are each equal to the number of Swamps you control.\n" +
        "{1}{B}: Regenerate Korlash.\n" +
        "Grandeur — Discard another card named Korlash, Heir to Blackblade: Search your library " +
        "for up to two Swamp cards, put them onto the battlefield tapped, then shuffle."

    dynamicStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.SWAMP)).count())

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Any.named("Korlash, Heir to Blackblade"))
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype(Subtype.SWAMP),
            count = 2,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true,
            shuffleAfter = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32f1f022-da7f-49a4-881d-b3a2c54c38eb.jpg?1783943109"
    }
}
