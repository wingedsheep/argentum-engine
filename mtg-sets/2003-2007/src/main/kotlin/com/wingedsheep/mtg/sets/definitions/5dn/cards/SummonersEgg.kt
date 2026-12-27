package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val SummonersEgg = card("Summoner's Egg") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Egg"
    power = 0
    toughness = 4
    oracleText = "Imprint — When this creature enters, you may exile a card from your hand face down.\n" +
        "When this creature dies, turn the exiled card face up. If it's a creature card, put it onto the " +
        "battlefield under your control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.You)
            val card = chooseUpTo(1, hand, prompt = "You may exile a card from your hand face down")
            exile(card, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val imprinted = gather(CardSource.FromLinkedExile())
            turnFaceUp(imprinted)
            move(imprinted, CardDestination.ToZone(Zone.BATTLEFIELD), filter = GameObjectFilter.Creature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3581ac02-5dab-423a-9cf3-275d9203f26d.jpg?1783944372"
        ruling("2004-12-01", "The card is imprinted face down. This means that other players don’t know what the card is and you can’t look at the card once it’s imprinted (until it’s turned face up, of course). Note that effects that exile cards, including all previous imprint cards, exile those cards face up unless the effect says otherwise.")
        ruling("2004-12-01", "If the card is not a creature card when it’s turned face up, it remains exiled face up.")
        ruling("2004-12-01", "Any “When this creature is turned face up” abilities that the exiled card may have don’t trigger because the card isn’t being turned face up while it’s on the battlefield.")
    }
}
