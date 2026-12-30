package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val LucyMacLeanPositivelyArmed = card("Lucy MacLean, Positively Armed") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Survivor"
    power = 3
    toughness = 5
    oracleText = "Golden Rule — Whenever a token enters, you may have target player other than its controller create a token that's a copy of it, then you draw a card if an opponent created a token this way. Do this only once each turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.token()).enters()
        val recipient = target(TargetPlayer(
            restriction = Conditions.Not(Conditions.candidateIs(Player.ControllerOfTriggeringEntity)),
            descriptionOverride = "target player other than its controller",
        ))
        effectOncePerTurn = true
        effect = Effects.May(
            Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, controller = recipient) then
                Effects.If(
                    // CR 111.2: the creator owns the token, including after a replacement.
                    condition = Conditions.CollectionContainsMatch(CollectionSlot.CreatedTokens, GameObjectFilter.Any.ownedByOpponent()),
                    then = Effects.DrawCards(1)
                ),
            prompt = "Have the targeted player create a copy of the token?"
        )
        description = "Golden Rule — Whenever a token enters, you may have target player other than its controller create a token " +
            "that's a copy of it, then you draw a card if an opponent created a token this way. Do this only once each turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2447"
        artist = "Ryan Valle"
        flavorText = "\"The mission of the Vaults should be important to everyone.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a5150ee-d177-48f5-9c93-edfaa95922ab.jpg?1783904272"
    }
}
