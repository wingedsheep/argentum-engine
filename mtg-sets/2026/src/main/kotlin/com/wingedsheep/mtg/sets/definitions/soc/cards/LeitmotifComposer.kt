package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeitmotifComposer = card("Leitmotif Composer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Bard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a player, draw a card.\n" +
        "Whenever you cast an instant or sorcery spell with mana value 5 or greater, create a token that's " +
        "a copy of this creature.\n" +
        "{2}{U}: Creatures named Leitmotif Composer can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery.manaValueAtLeast(5))
        effect = Effects.CreateTokenCopyOfSelf()
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.named("Leitmotif Composer")), Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2511b281-f822-427c-ac5f-d376b64fa6cf.jpg?1783903861"
        ruling("2026-03-20", "For spells on the stack with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
        ruling("2026-03-20", "Leitmotif Composer's second ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving.")
        ruling("2026-03-20", "In the unusual case where Leitmotif Composer becomes a copy of something else while its triggered ability is on the stack but before it resolves, the token will enter as a copy of whatever Leitmotif Composer is copying.")
        ruling("2026-03-20", "The token copy will have Leitmotif Composer's ability and will be able to create copies of itself.")
        ruling("2026-03-20", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2026-03-20", "The token doesn't copy whether Leitmotif Composer is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
