package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BladegriffPrototype = card("Bladegriff Prototype") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Griffin"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, destroy target nonland permanent of that " +
        "player's choice that one of your opponents controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetObject(
            filter = TargetFilter.NonlandPermanent.opponentControls(),
            chooser = TargetChooser.TriggeringPlayer,
        ))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "300"
        artist = "Johann Bodin"
        flavorText = "The new model has improved aerodynamics but introduced a few glitches in the targeting system."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3c9b4fb-cfb6-4e5a-b23a-9aad9f69710e.jpg?1783928763"
        ruling("2020-11-10", "Even though the player who was dealt damage chooses the target for Bladegriff Prototype's ability, you are the controller of the ability.")
        ruling("2020-11-10", "If an opponent dealt damage by Bladegriff Prototype leaves the game before the triggered ability goes on the stack (most likely because that player's life total was reduced to 0 or less in combat), you choose another opponent to choose the target permanent.")
    }
}
