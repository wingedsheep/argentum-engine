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

val RithsGrove = card("Rith's Grove") {
    colorIdentity = "WRG"
    typeLine = "Land — Lair"
    oracleText = "When this land enters, sacrifice it unless you return a non-Lair land you control to its owner's " +
        "hand.\n" +
        "{T}: Add {R}, {G}, or {W}."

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
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Scott Bailey"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/740fa25d-9c1f-44eb-9eb4-0dd514cb315a.jpg?1783945598"
        ruling("2005-08-01", "This land is of type \"Lair\" only; other subtypes have been removed. It is not a basic land.")
        ruling("2004-10-04", "If you don't want to unsummon a land, you can play this card then tap it for mana before the enters ability resolves. You may then choose to sacrifice it instead of unsummoning a land.")
    }
}
