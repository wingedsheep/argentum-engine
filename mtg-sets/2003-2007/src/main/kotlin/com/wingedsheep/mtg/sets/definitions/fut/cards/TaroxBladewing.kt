package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tarox Bladewing — Future Sight #123
 * {2}{R}{R}{R} · Legendary Creature — Dragon · 4/3
 *
 * Flying, haste
 * Grandeur — Discard another card named Tarox Bladewing: Tarox Bladewing gets +X/+X until end of
 * turn, where X is its power.
 *
 * Grandeur is an ability word; the discard draws from hand, so the Tarox on the battlefield is never
 * a candidate and "another" holds automatically (same shape as Oriss, Samite Guardian). The pump
 * mirrors Chameleon Colossus: X is read once as the ability resolves (ruling 2007-05-01) off the
 * source's projected power, and a negative power counts as 0.
 */
val TaroxBladewing = card("Tarox Bladewing") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Dragon"
    power = 4
    toughness = 3
    oracleText = "Flying, haste\n" +
        "Grandeur — Discard another card named Tarox Bladewing: Tarox Bladewing gets +X/+X until " +
        "end of turn, where X is its power."

    keywords(Keyword.FLYING, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Any.named("Tarox Bladewing"))
        val x = DynamicAmounts.nonNegative(DynamicAmounts.sourcePower())
        effect = Effects.ModifyStats(x, x, EffectTarget.Self)
        description = "Grandeur — Discard another card named Tarox Bladewing: Tarox Bladewing gets " +
            "+X/+X until end of turn, where X is its power."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Aleksi Briclot"
        flavorText = "Despising his siblings as insults to his line, he finds and devours each in turn."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b06bd73-c45a-4560-bd8d-413608c5f89e.jpg?1783943100"
        ruling(
            "2007-05-01",
            "The +X/+X bonus is based on Tarox Bladewing's power at the time the ability resolves. It " +
                "won't change if Tarox's power changes later in the turn."
        )
    }
}
