package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VolrathsDungeon = card("Volrath's Dungeon") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Pay 5 life: Destroy this enchantment. Any player may activate this ability but only during their " +
        "turn.\n" +
        "Discard a card: Target player puts a card from their hand on top of their library. Activate only " +
        "as a sorcery."

    activatedAbility {
        cost = Costs.PayLife(5)
        effect = Effects.Destroy(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay, ActivationRestriction.OnlyDuringYourTurn)
    }

    activatedAbility {
        cost = Costs.Discard()
        val t = target(Targets.Player)
        effect = Effects.ForEachPlayer(t.asPlayer, Effects.Pipeline {
            val chosen = chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to put on top of your library")
            toLibraryTop(chosen)
        })
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4ab28e1-74e1-4c4e-920f-a658c6a44d75.jpg?1783946514"
    }
}
