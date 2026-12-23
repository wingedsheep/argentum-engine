package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val CrownOfDoom = card("Crown of Doom") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a creature attacks you or a planeswalker you control, it gets +2/+0 until end of turn.\n" +
        "{2}: Target player other than this artifact's owner gains control of it. Activate only during " +
        "your turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingYouOrYourPlaneswalkers()).attacks()
        effect = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity)
        description = "Whenever a creature attacks you or a planeswalker you control, it gets +2/+0 until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        val recipient = target(
            TargetPlayer(
                restriction = Conditions.Not(Conditions.candidateIs(Player.OwnerOf("this artifact", EffectTarget.Self))),
                descriptionOverride = "target player other than this artifact's owner",
            )
        )
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
        effect = Effects.GiveControl(EffectTarget.Self, recipient)
        description = "{2}: Target player other than this artifact's owner gains control of it. Activate only during your turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Jasper Sandner"
        flavorText = "Every head it rests upon winds up severed."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/201a7054-e4e8-4e5a-a002-319fcd210994.jpg?1783938863"
        ruling("2014-11-07", "You are Crown of Doom’s owner if it started the game in your deck. Therefore, once you hand off the Crown, your opponents cannot give it back to you by activating its ability (although other effects, such as the one Zedruu the Greathearted’s ability creates, may do this).")
    }
}
