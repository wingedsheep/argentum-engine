package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val ZaxaraTheExemplary = card("Zaxara, the Exemplary") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Nightmare Hydra"
    power = 2
    toughness = 3
    oracleText = "Deathtouch\n" +
        "{T}: Add two mana of any one color.\n" +
        "Whenever you cast a spell with {X} in its mana cost, create a 0/0 green Hydra creature token, " +
        "then put X +1/+1 counters on it."

    keywords(Keyword.DEATHTOUCH)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(amount = 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.HasXInCost))
        effect = Effects.CreateToken(
                power = 0,
                toughness = 0,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Hydra"),
                imageUri = "https://cards.scryfall.io/normal/front/e/b/ebe2f431-75b6-4c3c-a601-15814752ea6c.jpg?1783931099",
            ) then Effects.AddCountersToCollection(
                CollectionSlot.CreatedTokens,
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.xValueOfTriggeringSpell(),
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "20"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c07de85d-343e-49e0-b438-ddf1342ab654.jpg?1783931226"
        ruling("2020-04-17", "The Hydra token enters the battlefield as a 0/0 creature. Any abilities that modify or trigger on this event apply. After the token is on the battlefield but before any player can take actions, +1/+1 counters are put onto the token.")
        ruling("2020-04-17", "If the spell you cast has {X}{X} in its mana cost, the token gets only X counters, not twice X.")
        ruling("2020-04-17", "If X is 0, the 0/0 Hydra token will die immediately after the ability's done resolving unless something else is raising its toughness.")
        ruling("2020-04-17", "The value of X in Zaxara's last ability is the value of X of the spell you cast.")
        ruling("2020-04-17", "If an effect, such as that of Parallel Lives, causes Zaxara's ability to create multiple Hydra tokens, they each receive X +1/+1 counters.")
    }
}
