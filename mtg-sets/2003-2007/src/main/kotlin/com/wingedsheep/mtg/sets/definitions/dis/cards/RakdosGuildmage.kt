package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RakdosGuildmage = card("Rakdos Guildmage") {
    manaCost = "{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Shaman"
    power = 2
    toughness = 2
    oracleText = "({B/R} can be paid with either {B} or {R}.)\n" +
        "{3}{B}, Discard a card: Target creature gets -2/-2 until end of turn.\n" +
        "{3}{R}: Create a 2/1 red Goblin creature token with haste. Exile it at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}"), Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-2, -2, t)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{R}")
        effect = Effects.CreateToken(
            power = 2,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin"),
            keywords = setOf(Keyword.HASTE),
            exileAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e01fef8-5563-4dec-ab8e-e486e19e202c.jpg?1783943388"
        ruling("2006-05-01", "If the second ability is activated during the end step, the token won't be exiled until the following turn's end step.")
    }
}
