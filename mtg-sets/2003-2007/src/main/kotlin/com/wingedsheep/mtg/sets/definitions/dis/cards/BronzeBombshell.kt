package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BronzeBombshell = card("Bronze Bombshell") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 4
    toughness = 1
    oracleText = "When a player other than this creature's owner controls it, that player sacrifices it. If the " +
        "player does, this creature deals 7 damage to the player."

    // The ability's controller is the non-owner who controls the creature, so "that player" is the controller.
    stateTriggeredAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.youDontOwn())
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            then = Effects.DealDamage(7, EffectTarget.Controller),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "When a player other than this creature's owner controls it, that player sacrifices it. If " +
            "the player does, this creature deals 7 damage to the player."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "Martina Pilcerova"
        flavorText = "\"Ooh, shiny! Let's pull off the chain and take her with us.\"\n—Ukl, Gruul raider, last words"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f2ec20d-b862-4f13-989c-aa88efa51cdf.jpg?1783943383"
        ruling(
            "2006-05-01",
            "This ability is a state trigger. Once it triggers, it won't trigger again while the ability is on the " +
                "stack. If the triggered ability leaves the stack and the creature is still on the battlefield " +
                "under the control of a player other than its owner, the ability will immediately trigger again."
        )
        ruling(
            "2006-05-01",
            "Bronze Bombshell deals 7 damage only if it was sacrificed as a result of its ability. If it leaves the " +
                "battlefield or changes controllers before the ability resolves, it can't be sacrificed and won't " +
                "deal damage."
        )
    }
}
