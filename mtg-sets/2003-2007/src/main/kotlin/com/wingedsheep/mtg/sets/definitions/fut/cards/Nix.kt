package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nix — Future Sight #55 (canonical / earliest real printing, 2007)
 * {U} · Instant
 *
 * Counter target spell if no mana was spent to cast it.
 *
 * Nix targets any spell; the mana-spent check happens on resolution (ruling). It reads the
 * total mana actually paid, recorded on the spell's `SpellOnStackComponent` — so a {0} spell, a
 * spell cast without paying its mana cost, and a copy (whose mana-spent buckets start at 0)
 * are all countered, while a spell that had any mana paid for it (morph's {3}, a Trinisphere tax)
 * is not, regardless of its mana value. The record belongs to the spell, not its current
 * controller, so a Commandeered spell still reads what its original caster paid.
 */
val Nix = card("Nix") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell if no mana was spent to cast it."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.manaSpentToCast(spell),
                ComparisonOperator.EQ,
                0
            ),
            then = Effects.CounterSpell()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Brian Despain"
        flavorText = "\"There is no shortcut to work done true and well. The Creators learned this to their sorrow, the first time they made the world.\"\n—Githri the Prisoner"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dab4f64-2a91-409a-b83b-45b22afd22ff.jpg?1783943116"
        ruling("2007-05-01", "Nix can target any spell. The condition is checked only on resolution.")
        ruling("2007-05-01", "Nix doesn't check whether a spell's mana cost is 0. Rather, it checks how much mana was actually spent to cast it. It can counter a spell with mana cost 0 (such as Slaughter Pact), a spell cast via an alternative nonmana cost (such as Allosaurus Rider) or alternative cost of {0} (such as Basking Rootwalla), a spell whose cost to cast it was reduced to 0 (such as Frogmite), a spell cast without paying its cost due to an effect (such as suspend or Mindleech Mass's ability), or a copy of a spell, among other possibilities. It will not counter a spell that had an additional or alternative mana cost paid to cast it, regardless of that spell's mana value (such as a face-down spell cast with morph, or an Ornithopter cast while Trinisphere is on the battlefield, for example).")
        ruling("2007-05-01", "Nix checks whether any player paid mana to cast the spell, not whether its current controller did. If Commandeer is cast on a spell, then Nix is cast on that spell, Nix won't counter it unless the player who originally cast that spell spent no mana to cast it.")
    }
}
