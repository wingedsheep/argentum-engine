package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val VolcanicOffering = card("Volcanic Offering") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target nonbasic land you don't control and target nonbasic land of an opponent's choice " +
        "you don't control.\n" +
        "Volcanic Offering deals 7 damage to target creature you don't control and 7 damage to target " +
        "creature of an opponent's choice you don't control."

    spell {
        val land = TargetFilter.NonbasicLand.youDontControl()
        val creature = TargetFilter.Creature.youDontControl()
        val mine = target(land)
        val myCreature = target(creature)
        val theirs = target(land, chooser = TargetChooser.Opponent)
        val theirCreature = target(creature, chooser = TargetChooser.Opponent)
        effect = Effects.Destroy(mine) then Effects.Destroy(theirs) then
            Effects.DealDamage(7, myCreature) then Effects.DealDamage(7, theirCreature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Eric Velhagen"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f97b11f2-275b-48e2-be96-a42ce2dbfd90.jpg?1783938866"
        ruling("2014-11-07", "The chosen opponent for each effect may choose the same target nonbasic land or creature you don’t control that you did.")
        ruling("2014-11-07", "You may choose the same opponent for each of the effects, or you may choose different opponents. None of the affected players are targets of the spell.")
        ruling("2014-11-07", "Unlike the other Offerings, you choose the opponents for Volcanic Offering as you cast the spell because those players are involved in choosing the spell’s targets.")
    }
}
