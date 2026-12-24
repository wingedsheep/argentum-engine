package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val AcornCatapult = card("Acorn Catapult") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: This artifact deals 1 damage to any target. That permanent's controller or that player " +
        "creates a 1/1 green Squirrel creature token."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val victim = target(Targets.Any)
        val squirrel = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Squirrel"),
            imageUri = "https://cards.scryfall.io/normal/front/5/a/5a6ec62e-0e9b-4312-bfe8-cc85d76fd9e0.jpg?1783909765"
        )
        effect = Effects.DealDamage(1, victim) then Effects.If(
            condition = Conditions.TargetIsPlayer(),
            then = Effects.ForEachPlayer(Player.TargetPlayer, squirrel),
            otherwise = Effects.ForEachPlayer(Player.ControllerOf("target"), squirrel)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "241"
        artist = "Jesper Ejsing"
        flavorText = "The Kalonian word for \"ammunition\" is the same as the word for \"bait.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/3/834354a3-f984-4882-bc71-080112107e64.jpg?1783941161"
        ruling("2011-09-22", "If the ability resolves, but the damage is prevented or redirected, the targeted player or the controller of the targeted creature puts the Squirrel token onto the battlefield, regardless of how much damage was dealt or what the damage was ultimately dealt to.")
        ruling("2011-09-22", "If the permanent or player is an illegal target when the ability tries to resolve, it won't resolve and none of its effects will happen. No Squirrel will be created.")
    }
}
