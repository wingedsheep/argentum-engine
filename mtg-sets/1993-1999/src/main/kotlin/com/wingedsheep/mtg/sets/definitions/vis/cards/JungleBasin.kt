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

val JungleBasin = card("Jungle Basin") {
    colorIdentity = "G"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "When this land enters, sacrifice it unless you return an untapped Forest you control to its " +
        "owner's hand.\n" +
        "{T}: Add {C}{G}."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.enters()
        // Choose on resolution. Even this land qualifies if it has gained the subtype and untapped.
        effect = Effects.Pipeline {
            val lands = gather(CardSource.BattlefieldMatching(
                filter = GameObjectFilter.Land.withSubtype(Subtype.FOREST).untapped(),
                player = Player.You
            ))
            val returned = chooseUpTo(
                1, from = lands,
                prompt = "Return an untapped Forest you control to its owner's hand or sacrifice Jungle Basin",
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
        effect = Effects.AddColorlessMana(1) then Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "164"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc3146db-2f86-4728-9af1-ff651f871652.jpg?1783946970"
        ruling("2006-02-01", "This has a triggered ability when it enters, not a replacement effect, as previously worded.")
    }
}
