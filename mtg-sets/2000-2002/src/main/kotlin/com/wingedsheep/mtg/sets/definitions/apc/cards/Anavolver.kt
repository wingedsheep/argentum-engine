package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Anavolver = card("Anavolver") {
    manaCost = "{3}{G}"
    colorIdentity = "UBG"
    typeLine = "Creature — Volver"
    power = 3
    toughness = 3
    oracleText = "Kicker {1}{U} and/or {B} (You may pay an additional {1}{U} and/or {B} as you cast this spell.)\n" +
        "If this creature was kicked with its {1}{U} kicker, it enters with two +1/+1 counters on it and " +
        "with flying.\n" +
        "If this creature was kicked with its {B} kicker, it enters with a +1/+1 counter on it and with " +
        "\"Pay 3 life: Regenerate this creature.\""

    keywordAbility(KeywordAbility.kicker("{1}{U}"))
    keywordAbility(KeywordAbility.kicker("{B}"))

    replacementEffect(
        EntersWithCounters(count = 2, selfOnly = true, condition = Conditions.WasKickedWithFirstKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithFirstKicker,
            keywords = listOf(Keyword.FLYING)
        )
    )

    replacementEffect(
        EntersWithCounters(count = 1, selfOnly = true, condition = Conditions.WasKickedWithSecondKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithSecondKicker,
            activatedAbilities = listOf(grantedActivatedAbility {
                cost = Costs.PayLife(3)
                effect = Effects.Regenerate(EffectTarget.Self)
            })
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e685a8c-fba6-495f-ac0f-1ff5456b22d0.jpg?1783945341"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
