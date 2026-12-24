package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AshadTheLoneCyberman = card("Ashad, the Lone Cyberman") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Artifact Creature — Cyberman"
    power = 3
    toughness = 3
    oracleText = "The first nonlegendary artifact spell you cast each turn has casualty 2. (As you cast it, you may " +
        "sacrifice a creature with power 2 or greater. When you do, copy it. A copy of an artifact spell " +
        "becomes a token.)\n" +
        "Whenever you sacrifice another creature, put a +1/+1 counter on Ashad."

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.CASUALTY, spellFilter = GameObjectFilter.Artifact.nonlegendary(), keywordParameter = 2, firstOfTypesEachTurn = setOf(CardType.ARTIFACT))
    }

    triggeredAbility {
        trigger = Triggers.you.sacrificesAnother(GameObjectFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Eric Wilkerson"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2dc19e32-4f78-492f-8586-54ad4ae6fcec.jpg?1783914640"
        ruling("2023-10-13", "You may sacrifice only one creature to pay a spell's casualty cost, and you copy the spell only once.")
        ruling("2023-10-13", "The copy of the spell is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2023-10-13", "Casualty 2 means \"As an additional cost to cast this spell, you may sacrifice a creature with power 2 or greater.\" and \"When you cast this spell, if a casualty cost was paid for it, copy it. If the spell has any targets, you may choose new targets for the copy.\"")
        ruling("2023-10-13", "If you pay the casualty cost of a spell, the copy will resolve before the original spell.")
    }
}
