package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vengeful Firebrand — Morningtide #111
 * {3}{R} · Creature — Elemental Warrior · 5/2
 *
 * This creature has haste as long as a Warrior card is in your graveyard.
 * {R}: This creature gets +1/+0 until end of turn.
 *
 * A self-scoped haste grant gated on [Conditions.GraveyardContainsSubtype] (Markov Crusader's
 * conditional-haste shape), plus the Firebreathing-style self pump.
 */
val VengefulFirebrand = card("Vengeful Firebrand") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warrior"
    power = 5
    toughness = 2
    oracleText = "This creature has haste as long as a Warrior card is in your graveyard.\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.HASTE, GroupFilter.source()),
            condition = Conditions.GraveyardContainsSubtype(Subtype.WARRIOR),
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "William O'Connor"
        flavorText = "The flame of a warrior is never extinguished."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5db7e33-188f-4d66-a58b-7b5c5760a773.jpg?1783942781"
    }
}
