package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val StardewValley = card("Stardew Valley") {
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}, Tap an untapped creature you control: Create a Food token.\n" +
        "{3}, {T}: Choose target permanent you control. Draw a card, then another player of your choice may gain control of that permanent. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.TapPermanents(1, GameObjectFilter.Creature))
        effect = Effects.CreateFood()
    }

    activatedAbility {
        val permanent = target(TargetFilter.Permanent.youControl())
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        timing = TimingRule.SorcerySpeed
        effect = Effects.Pipeline {
            run(Effects.DrawCards(1))
            val others = collectFrom(Player.EachOtherPlayer) { storePlayer() }
            val recipient = chooseExactly(1, others, prompt = "Choose another player", useTargetingUI = true)
            forEachPlayer(recipient.asPlayers) {
                run(Effects.May(Effects.GainControl(permanent), prompt = "Gain control of the chosen permanent?"))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2801"
        artist = "ConcernedApe"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9979db80-83f6-41ed-aea2-0c222e923add.jpg?1785322037"
    }
}
