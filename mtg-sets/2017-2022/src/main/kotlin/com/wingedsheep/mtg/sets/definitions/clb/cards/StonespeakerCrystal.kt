package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val StonespeakerCrystal = card("Stonespeaker Crystal") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add {C}{C}.\n" +
        "{2}, {T}, Sacrifice this artifact: Exile any number of target players' graveyards. Draw a card."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetPlayer(unlimited = true))
        effect = Effects.Pipeline {
            move(gather(Zone.GRAVEYARD, Player.EachTargetedPlayer), CardDestination.ToZone(Zone.EXILE))
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "338"
        artist = "Robin Olausson"
        flavorText = "It whispers words spoken centuries ago, coaxing wisdom from the ghosts of civilizations past."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c99e6e1-3b88-4d2f-bc5d-70439585a063.jpg?1783922664"
        ruling("2022-06-10", "You choose any number of target players as you put Stonespeaker Crystal's ability on the stack and exile their graveyards as it resolves. You may not target a player and then choose not to exile their graveyard.")
        ruling("2022-06-10", "You may choose to target no players while activating the last ability if you just want to draw a card.")
    }
}
