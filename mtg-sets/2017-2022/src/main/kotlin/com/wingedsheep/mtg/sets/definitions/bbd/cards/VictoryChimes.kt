package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.UntapSelfDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val VictoryChimes = card("Victory Chimes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Untap this artifact during each other player's untap step.\n" +
        "{T}: A player of your choice adds {C}."

    staticAbility {
        ability = UntapSelfDuringOtherUntapSteps
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val chosen = selectTarget(TargetPlayer(descriptionOverride = "a player"), nonTargeting = true)
            run(Effects.AddColorlessMana(1, recipient = chosen.asTarget))
        }
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Uriah Voth"
        flavorText = "The favored noisemaker of goblins ever since the wardens cracked down on explosives."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f24a267-ae8d-4889-8875-7c7cb901d36d.jpg?1783934849"
        ruling("2018-06-08", "Victory Chimes also untaps as normal during your untap step.")
        ruling("2018-06-08", "The activated ability of Victory Chimes is a mana ability and doesn’t use the stack. However, you can’t normally activate mana abilities when another player is asked to pay mana. If you’d like to give someone else mana, you must give them mana before they need it.")
    }
}
