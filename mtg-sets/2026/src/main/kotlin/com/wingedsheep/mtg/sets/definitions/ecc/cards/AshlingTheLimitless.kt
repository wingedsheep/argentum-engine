package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AshlingTheLimitless = card("Ashling, the Limitless") {
    manaCost = "{2}{R}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Elemental Sorcerer"
    power = 2
    toughness = 3
    oracleText = "Elemental permanent spells you cast from your hand gain evoke {4} as you cast them. (If you cast " +
        "a spell for its evoke cost, it's sacrificed when it enters.)\n" +
        "Whenever you sacrifice a nontoken Elemental, create a token that's a copy of it. The token gains " +
        "haste until end of turn. At the beginning of your next end step, sacrifice it unless you pay " +
        "{W}{U}{B}{R}{G}."

    staticAbility {
        ability = GrantAlternativeCastingCost(
            cost = "{4}",
            spellFilter = GameObjectFilter.Permanent.withSubtype("Elemental"),
            asEvokeFromHand = true
        )
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Permanent.nontoken().withSubtype("Elemental"))
        effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity) then
            Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                fireOnPlayer = EffectTarget.Controller,
                carry = listOf(CollectionSlot.CreatedTokens),
                effect = Effects.MayPay(
                    ManaCost.parse("{W}{U}{B}{R}{G}"),
                    then = Effects.Nothing,
                    otherwise = Effects.ForEachInCollection(
                        CollectionSlot.CreatedTokens, Effects.SacrificeTarget(EffectTarget.IterationEntity)
                    )
                )
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Kai Carpenter"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5924c01f-2815-4e37-b700-3ba6cc81e0e4.jpg?1783904607"
        ruling("2025-11-17", "If you pay the evoke cost, you can have the creature's own triggered ability or abilities resolve before the evoke triggered ability. You can cast spells after that ability resolves but before you have to sacrifice the creature.")
        ruling("2025-11-17", "If the copied permanent was copying something else, then the token enters as whatever that permanent copied.")
        ruling("2025-11-17", "Any enters abilities of the copied permanent will trigger when the token enters. Any \"as [this permanent] enters\" or \"[this permanent] enters with\" abilities of the copied permanent will also work.")
        ruling("2025-11-17", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an evoke cost), add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2025-11-17", "If the copied permanent had {X} in its mana cost, X is 0.")
        ruling("2025-11-17", "If Ashling leaves the battlefield after you've cast an Elemental permanent spell and paid its evoke cost but before that spell resolves, the permanent that spell becomes will still have evoke when it enters. As such, the triggered ability represented by evoke will still trigger, and when that abiltiy resolves, you'll still have to sacrifice that permanent.")
        ruling("2025-11-17", "The token created by Ashling's last ability copies exactly what was printed on the original permanent and nothing else (unless that creature was copying something else; see below). It doesn't copy whether that permanent was tapped or untapped, whether it had any counters on it or Auras and Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
    }
}
