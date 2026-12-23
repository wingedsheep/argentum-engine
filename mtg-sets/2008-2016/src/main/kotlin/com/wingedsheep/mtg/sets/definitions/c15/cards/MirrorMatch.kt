package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorMatch = card("Mirror Match") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Cast this spell only during the declare blockers step.\n" +
        "For each creature attacking you or a planeswalker you control, create a token that's a copy of " +
        "that creature and that's blocking that creature. Exile those tokens at end of combat."

    spell {
        castOnlyDuring(Step.DECLARE_BLOCKERS)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attackingYouOrYourPlaneswalkers()),
            Effects.Pipeline {
                val attacker = storeEntity(EffectTarget.IterationEntity)
                run(Effects.CreateTokenCopyOfTarget(attacker.asTarget, exileAtStep = Step.END_COMBAT))
                run(
                    Effects.ForEachInCollection(
                        CollectionSlot.CreatedTokens,
                        Effects.BecomeBlocking(EffectTarget.IterationEntity, attacker.asTarget, entering = true),
                    )
                )
            },
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e0b8b4c-75ce-4b1d-8943-c54555e9f015.jpg?1783938115"
        ruling("2015-11-04", "If Mirror Match creates more than one token for any given attacking creature (due to an effect such as the one Doubling Season creates), each of those tokens will enter the battlefield blocking the creature it’s a copy of. All of those tokens will be exiled by the delayed triggered ability.")
        ruling("2015-11-04", "The delayed triggered ability that exiles the tokens will trigger at end of combat no matter what happens to the original creature.")
        ruling("2015-11-04", "A token created by Mirror Match will be blocking the creature it’s copying even if that creature can’t be blocked or has an ability that would stop the token creature from blocking it (such as menace or protection). This is also true even if the token creature has an ability that would stop it from being declared as a blocker.")
        ruling("2015-11-04", "If the tokens aren’t creatures (perhaps because the attacking creature was an animated land), they’ll enter the battlefield but they won’t be blocking. Attacking creatures that weren’t otherwise blocked will remain unblocked.")
        ruling("2015-11-04", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2015-11-04", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2015-11-04", "Although the tokens enter the battlefield blocking, they were never declared as blockers. Abilities that trigger whenever a creature blocks won’t trigger. If there are any costs to have a creature block, those costs won’t apply to the tokens.")
        ruling("2015-11-04", "Each token copies exactly what was printed on the original creature and nothing else (unless that permanent is copying something else or is a token; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2015-11-04", "If the copied creature is a token, the token created by Mirror Match copies the original characteristics of that token as stated by the effect that put the token onto the battlefield.")
        ruling("2015-11-04", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied.")
    }
}
