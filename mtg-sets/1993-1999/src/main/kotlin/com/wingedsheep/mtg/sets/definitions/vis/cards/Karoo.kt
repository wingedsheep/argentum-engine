package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.references.Player

val Karoo = card("Karoo") {
    colorIdentity = "W"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "When this land enters, sacrifice it unless you return an untapped Plains you control to its " +
        "owner's hand.\n" +
        "{T}: Add {C}{W}."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.enters()
        // Choose on resolution. Even this land qualifies if it has gained the subtype and untapped.
        effect = Effects.Pipeline {
            val lands = gather(CardSource.BattlefieldMatching(
                filter = GameObjectFilter.Land.withSubtype(Subtype.PLAINS).untapped(),
                player = Player.You
            ))
            val returned = chooseUpTo(
                1, from = lands,
                prompt = "Return an untapped Plains you control to its owner's hand or sacrifice Karoo",
                useTargetingUI = true
            )
            ifNotEmpty(returned) {
                toHand(returned)
            } orElse {
                run(SacrificeSelfEffect)
            }
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1) then Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Zina Saunders"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d786815c-53ec-483e-ad56-382778a57b1a.jpg?1783946970"
        ruling("2006-02-01", "This has a triggered ability when it enters, not a replacement effect, as previously worded.")
    }
}
