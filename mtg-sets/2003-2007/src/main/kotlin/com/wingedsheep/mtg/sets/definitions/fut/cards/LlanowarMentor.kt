package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Llanowar Mentor — Future Sight #131
 * {G} · Creature — Elf Spellshaper · 1/1 · Uncommon
 *
 * {G}, {T}, Discard a card: Create a 1/1 green Elf Druid creature token named Llanowar Elves.
 * It has "{T}: Add {G}."
 *
 * The spellshaper cost of Firefright Mage over Careful Cultivation's mana-producing token; the token
 * is named "Llanowar Elves" but, being a token, has no mana cost (mana value 0).
 */
val LlanowarMentor = card("Llanowar Mentor") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{G}, {T}, Discard a card: Create a 1/1 green Elf Druid creature token named Llanowar Elves. " +
        "It has \"{T}: Add {G}.\""

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Elf", "Druid"),
            name = "Llanowar Elves",
            activatedAbilities = listOf(
                ActivatedAbility(
                    cost = Costs.Tap,
                    effect = Effects.AddMana(Color.GREEN),
                    isManaAbility = true,
                    timing = TimingRule.ManaAbility,
                    descriptionOverride = "{T}: Add {G}."
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/c/b/cbcb0668-e88c-4462-b079-34f140c0277e.jpg?1783927695"
        )
        description = "{G}, {T}, Discard a card: Create a 1/1 green Elf Druid creature token named Llanowar Elves " +
            "with \"{T}: Add {G}.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b23f0074-40ad-4057-a672-42ed4f9564c0.jpg?1783943098"
        ruling("2021-03-19", "Unlike the card Llanowar Elves, the token has no mana cost. Its mana value is 0.")
    }
}
