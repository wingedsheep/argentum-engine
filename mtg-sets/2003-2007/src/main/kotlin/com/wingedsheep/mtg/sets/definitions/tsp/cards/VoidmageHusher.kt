package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Voidmage Husher — Time Spiral #92
 * {3}{U} · Creature — Human Wizard · 2/2 · Uncommon
 *
 * Flash
 * When this creature enters, counter target activated ability. (Mana abilities can't be targeted.)
 * Whenever you cast a spell, you may return this creature to its owner's hand.
 *
 * The enters trigger is Squelch's counter on Tishana's Tidebinder's chassis: a
 * [TargetFilter.ActivatedAbilityOnStack] target (`CardPredicate.IsActivatedAbility`, so triggered
 * abilities — the Husher's own included — and spells are never offered, and mana abilities never
 * reach the stack). The target is mandatory; with no activated ability on the stack the trigger is
 * removed for lack of a target. The cast trigger is an optional self-bounce, so flashing it in again
 * later reuses the counter.
 */
val VoidmageHusher = card("Voidmage Husher") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "When this creature enters, counter target activated ability. (Mana abilities can't be targeted.)\n" +
        "Whenever you cast a spell, you may return this creature to its owner's hand."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(TargetFilter.ActivatedAbilityOnStack)
        effect = Effects.CounterAbility()
        description = "When this creature enters, counter target activated ability. " +
            "(Mana abilities can't be targeted.)"
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        optional = true
        effect = Effects.ReturnToHand(EffectTarget.Self)
        description = "Whenever you cast a spell, you may return this creature to its owner's hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9765c83-fe52-43c5-9466-7318809bbfe0.jpg?1783943237"
        ruling(
            "2016-06-08",
            "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some " +
                "keywords are activated abilities and will have colons in their reminder text."
        )
    }
}
