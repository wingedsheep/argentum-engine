package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val MuseVessel = card("Muse Vessel") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target player exiles a card from their hand. Activate only as a sorcery.\n" +
        "{1}: Choose a card exiled with this artifact. You may play that card this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        timing = TimingRule.SorcerySpeed
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val chosen = chooseExactly(1, hand, chooser = Chooser.TargetPlayer, prompt = "Choose a card to exile")
            exile(chosen, owner = player.asPlayer, linkToSource = true)
        }
        description = "{3}, {T}: Target player exiles a card from their hand. Activate only as a sorcery."
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            val chosen = chooseExactly(1, exiled, prompt = "Choose a card you may play this turn")
            run(Effects.GrantMayPlayFromExile(chosen))
        }
        description = "{1}: Choose a card exiled with this artifact. You may play that card this turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10482209-19b1-4941-9133-f2764eeba092.jpg?1783943382"
        ruling(
            "2006-05-01",
            "Only cards exiled as a result of the first ability can be played as a result of the second ability."
        )
    }
}
