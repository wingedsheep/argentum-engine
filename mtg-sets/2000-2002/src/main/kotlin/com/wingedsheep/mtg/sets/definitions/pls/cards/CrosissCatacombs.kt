package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrosissCatacombs = card("Crosis's Catacombs") {
    colorIdentity = "UBR"
    typeLine = "Land — Lair"
    oracleText = "When this land enters, sacrifice it unless you return a non-Lair land you control to its owner's " +
        "hand.\n" +
        "{T}: Add {U}, {B}, or {R}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val eligible = gather(
                filter = GameObjectFilter.Land.notSubtype(Subtype("Lair")),
                player = Player.You
            )
            val returned = chooseUpTo(
                1, from = eligible, useTargetingUI = true,
                prompt = "Return a non-Lair land you control or sacrifice this land"
            )
            ifNotEmpty(returned) { toHand(returned) } orElse {
                run(Effects.SacrificeTarget(EffectTarget.Self))
            }
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7caad74f-c0d0-4eca-94be-b89a2c9a3980.jpg?1783945599"
        ruling("2005-08-01", "This land is of type \"Lair\" only; other subtypes have been removed. It is not a basic land.")
        ruling("2004-10-04", "You can return a land that is tapped or untapped.")
        ruling("2004-10-04", "If you don't want to unsummon a land, you can play this card then tap it for mana before the enters ability resolves. You may then choose to sacrifice it instead of unsummoning a land.")
    }
}
