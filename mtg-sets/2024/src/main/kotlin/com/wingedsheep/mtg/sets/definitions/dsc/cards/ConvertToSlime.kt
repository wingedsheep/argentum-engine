package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ConvertToSlime = card("Convert to Slime") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Destroy up to one target artifact, up to one target creature, and up to one target enchantment.\n" +
        "Delirium — Then if there are four or more card types among cards in your graveyard, create an X/X " +
        "green Ooze creature token, where X is the total mana value of permanents destroyed this way."

    spell {
        target(TargetFilter.Artifact, optional = true)
        target(TargetFilter.Creature, optional = true)
        target(TargetFilter.Enchantment, optional = true)
        effect = Effects.Pipeline {
            val destroyed = moveTracked(
                gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.GRAVEYARD),
                moveType = MoveType.Destroy
            )
            val size = DynamicAmounts.manaValueSumOf(destroyed)
            run(Effects.If(Conditions.Delirium(), Effects.CreateToken(
                power = 0, toughness = 0, colors = setOf(Color.GREEN),
                creatureTypes = setOf("Ooze"), dynamicPower = size, dynamicToughness = size,
                imageUri = "https://cards.scryfall.io/normal/front/d/1/d1821a53-1799-4162-b0b6-f8ab84a55c30.jpg?1783909274"
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "L.A. Draws"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4dfb147-10f6-49f1-b777-12125e87189b.jpg?1783909653"
        ruling("2024-09-20", "If you destroy some of your own permanents with Convert to Slime, they'll go to your graveyard in time for their types to be counted for the delirium ability.")
        ruling("2024-09-20", "Use the mana value of the destroyed permanents as they last existed on the battlefield to determine the value of X.")
    }
}
