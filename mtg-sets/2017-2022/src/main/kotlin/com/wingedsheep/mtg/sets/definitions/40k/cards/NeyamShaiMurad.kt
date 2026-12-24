package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NeyamShaiMurad = card("Neyam Shai Murad") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "Rogue Trader — Whenever Neyam Shai Murad deals combat damage to a player, you may have that " +
        "player return target permanent card from their graveyard to their hand. If you do, that player " +
        "chooses a permanent card in your graveyard, then you put it onto the battlefield under your control."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Permanent.ownedByTriggeringPlayer(), zone = Zone.GRAVEYARD))
        effect = Effects.May(
            Effects.IfYouDo(
                Effects.ReturnToHandFromGraveyard(t),
                Effects.Pipeline {
                    val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Permanent)
                    val chosen = chooseExactly(
                        1, cards, chooser = Chooser.TriggeringPlayer,
                        prompt = "Choose a permanent for your opponent to return to the battlefield"
                    )
                    move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
                },
                successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.RETURNED_TO_HAND)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/211fdfd5-af23-4a16-a80f-1d9ba5ccd255.jpg?1783920839"
        ruling("2022-10-07", "If the card in your opponent's graveyard isn't a legal target as the ability tries to resolve, it will be removed from the stack and your opponent won't get to choose a permanent card from your graveyard.")
        ruling("2022-10-07", "You choose the target card in your opponent's graveyard as you put the triggered ability on the stack. That opponent chooses the card in your graveyard as the ability resolves.")
    }
}
