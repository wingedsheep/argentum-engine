package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantShroudToController
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SolitaryConfinement = card("Solitary Confinement") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you discard a card.\n" +
        "Skip your draw step.\n" +
        "You have shroud. (You can't be the target of spells or abilities.)\n" +
        "Prevent all damage that would be dealt to you."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Discard(),
            suffer = Effects.SacrificeTarget(EffectTarget.Self),
        )
    }

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    staticAbility {
        ability = GrantShroudToController
    }

    replacementEffect(
        PreventDamage(amount = null, appliesTo = EventPattern.DamageEvent(recipient = Recipient.You))
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7a8eb7a-eb3f-405e-8f44-d8ea64d76386.jpg"
        ruling("2021-06-18", "If you sacrifice Solitary Confinement during upkeep, you have a draw step that turn.")
        ruling("2021-06-18", "The prevention applies to both combat and noncombat damage.")
    }
}
