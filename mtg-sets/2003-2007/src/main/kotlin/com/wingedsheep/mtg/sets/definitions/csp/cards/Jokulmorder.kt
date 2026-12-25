package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Jokulmorder
 *
 * "An Island" is any land with the subtype. It narrows the trigger event, so it is a
 * `triggerRestriction`: an Island that leaves or changes type in response doesn't stop the untap.
 */
val Jokulmorder = card("Jokulmorder") {
    manaCost = "{4}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Leviathan"
    power = 12
    toughness = 12
    oracleText = "Trample\n" +
        "This creature enters tapped.\n" +
        "When this creature enters, sacrifice it unless you sacrifice five lands.\n" +
        "This creature doesn't untap during your untap step.\n" +
        "Whenever you play an Island, you may untap this creature."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Sacrifice(GameObjectFilter.Land, 5),
            suffer = SacrificeSelfEffect
        )
    }

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.playsLand()
        triggerRestriction = Conditions.TriggeringSpellMatches(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))
        effect = Effects.May(Effects.Untap(EffectTarget.Self))
        description = "Whenever you play an Island, you may untap this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8bd1c2f-dab8-4f22-9400-a0e45618757a.jpg?1783943358"
    }
}
