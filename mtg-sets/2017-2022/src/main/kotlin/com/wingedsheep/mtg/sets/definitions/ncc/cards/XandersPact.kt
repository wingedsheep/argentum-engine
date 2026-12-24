package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val XandersPact = card("Xander's Pact") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Casualty 2 (As you cast this spell, you may sacrifice a creature with power 2 or greater. When " +
        "you do, copy this spell.)\n" +
        "Each opponent exiles the top card of their library. You may cast spells from among those cards " +
        "this turn. If you cast a spell this way, pay life equal to that spell's mana value rather than " +
        "pay its mana cost."

    keywordAbility(KeywordAbility.casualty(2))

    spell {
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.EachOpponent))
            exile(top)
            run(Effects.GrantMayPlayFromExile(top, nonLandOnly = true))
            run(Effects.GrantPlayWithoutPayingCost(top))
            run(Effects.GrantPlayWithAdditionalCost(top, Costs.additional.PayLifeEqualToManaValueOfSpell))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2154df0d-9d35-4a67-aeff-c9f224b969a2.jpg?1783923364"
        ruling("2022-04-29", "If you pay the casualty cost of a spell, the copy will resolve before the original spell.")
        ruling("2022-04-29", "If you cast a spell for another cost “rather than pay its mana cost,” you can't choose to cast it for any alternative costs such as a blitz cost. You can, however, pay additional costs, such as a casualty cost. If the spell has any mandatory additional costs, those must be paid to cast it.")
        ruling("2022-04-29", "The copy of the spell is created on the stack, so it's not “cast.” Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2022-04-29", "You may sacrifice only one creature to pay a spell's casualty cost, and you copy the spell only once.")
        ruling("2022-04-29", "Casualty N means “As an additional cost to cast this spell, you may sacrifice a creature with power N or greater.” and “When you cast this spell, if a casualty cost was paid for it, copy it. If the spell has any targets, you may choose new targets for the copy.”")
        ruling("2022-04-29", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
