package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IzzetChemister = card("Izzet Chemister") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Wizard"
    power = 1
    toughness = 3
    oracleText = "Haste\n" +
        "{R}, {T}: Exile target instant or sorcery card from your graveyard.\n" +
        "{1}{R}, {T}, Sacrifice this creature: Cast any number of cards exiled with this creature without " +
        "paying their mana costs."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
        effect = Effects.ExileLinkedToSource(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            castSpellsForFree(gather(CardSource.FromLinkedExile()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd672cb3-40c1-407f-889a-6cd5453067f3.jpg?1783935941"
        ruling("2018-03-16", "You must cast any of the exiled cards you wish to cast while Izzet Chemister's last ability is resolving. You can't cast them later in the turn. A sorcery cast this way will be cast at a time you normally wouldn't be able to.")
        ruling("2018-03-16", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, those must be paid to cast the card.")
        ruling("2018-03-16", "Any of the cards you don't cast will remain exiled.")
        ruling("2018-03-16", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2018-03-16", "The last ability of Izzet Chemister only lets you cast cards exiled by that card. If Izzet Chemister leaves the battlefield before you activate that ability, the exiled cards are lost forever.")
        ruling("2018-03-16", "You cast the exiled cards one at a time in any order. Later spells can target ones you cast earlier. None of the spells resolve until after you're done casting them all.")
    }
}
