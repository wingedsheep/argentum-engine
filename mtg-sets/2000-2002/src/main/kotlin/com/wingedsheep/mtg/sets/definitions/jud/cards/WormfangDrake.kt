package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WormfangDrake = card("Wormfang Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Drake"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature enters, sacrifice it unless you exile a creature you control other than this creature.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its owner's control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val creature = chooseUpTo(
                1, gather(GroupFilter.OtherCreaturesYouControl),
                prompt = "Exile another creature you control or choose none to sacrifice Wormfang Drake",
                selectedLabel = "Exile",
                useTargetingUI = true,
            )
            val exiled = moveTracked(creature, CardDestination.ToZone(Zone.EXILE), linkToSource = true)
            run(Effects.If(Conditions.Not(Conditions.CollectionContainsMatch(exiled)), SacrificeSelfEffect))
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6afd312-6448-4bd1-8539-0910cefead0d.jpg"
        ruling("2022-12-08", "You choose whether to exile a creature as the ability resolves. No player can respond between that choice and the exile or sacrifice.")
        ruling("2022-12-08", "You must sacrifice Wormfang Drake if you control no other creatures when the ability resolves.")
        ruling("2022-12-08", "If the Drake leaves before its first ability resolves, its return trigger resolves first. A creature you then exile stays in exile indefinitely.")
    }
}
