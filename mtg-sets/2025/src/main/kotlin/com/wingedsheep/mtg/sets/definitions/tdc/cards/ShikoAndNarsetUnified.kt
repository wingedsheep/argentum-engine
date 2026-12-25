package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShikoAndNarsetUnified = card("Shiko and Narset, Unified") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Spirit Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying, vigilance\n" +
        "Flurry — Whenever you cast your second spell each turn, copy that spell if it targets a permanent " +
        "or player, and you may choose new targets for the copy. If you don't copy a spell this way, draw " +
        "a card."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.triggeringSpellPermanentOrPlayerTargetCount(), ComparisonOperator.GTE, 1
            ),
            then = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity),
            otherwise = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Chris Rallis"
        flavorText = "For peace, lead by example."
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a42fc7d-52ac-4e95-9e04-8f8fa7f687c8.jpg?1783907190"
        ruling("2025-04-04", "You can’t choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2025-04-04", "An Aura spell requires a target, as defined by its enchant ability.")
        ruling("2025-04-04", "A resolving copy of a permanent spell becomes a token. That token isn’t “created” and won’t interact with abilities that care about tokens being created.")
        ruling("2025-04-04", "If the spell that’s copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2025-04-04", "The copy will have the same targets unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2025-04-04", "The copy is created on the stack, so it’s not “cast.” Abilities that trigger when a player casts a spell won’t trigger.")
        ruling("2025-04-04", "If the copied spell divides damage or distributes counters among a number of targets, the division and number of targets can’t be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2025-04-04", "If the spell that’s copied is modal (that is, it says “Choose one —” or the like), the copy will have the same mode or modes. You can’t choose different ones.")
        ruling("2025-04-04", "Shiko and Narset, Unified’s last ability and the copy it creates resolve before the spell it’s copying. They resolve even if the original spell is countered before the copy is created.")
        ruling("2025-04-04", "If the second spell you cast targets a permanent or player, you must copy that spell, even if it won’t be possible to choose legal targets for the copy. You can’t choose not to copy it in order to draw a card.")
        ruling("2025-04-04", "Spells that were cast before a permanent with flurry count. If that permanent was the first spell you cast that turn, the next spell you cast that turn is your second spell.")
    }
}
